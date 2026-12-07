package org.geysermc.geyser.platform.spigot.shaded.marcono1234.gson.recordadapter;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;

class ComponentTypeHelper {
   private ComponentTypeHelper() {
   }

   private static Type getUltimateTypeVariableBound(TypeVariable<?> typeVariable) {
      Type current = typeVariable;

      while (current instanceof TypeVariable) {
         TypeVariable<?> typeVar = (TypeVariable<?>)current;
         current = typeVar.getBounds()[0];
      }

      return current;
   }

   private static Class<?> getRawType(Type type) {
      if (type instanceof Class) {
         return (Class<?>)type;
      } else if (type instanceof GenericArrayType arrayType) {
         return getRawType(arrayType.getGenericComponentType()).arrayType();
      } else if (type instanceof ParameterizedType parameterizedType) {
         return (Class<?>)parameterizedType.getRawType();
      } else if (type instanceof TypeVariable<?> typeVariable) {
         return getRawType(getUltimateTypeVariableBound(typeVariable));
      } else if (type instanceof WildcardType wildcard) {
         return getRawType(wildcard.getUpperBounds()[0]);
      } else {
         throw new AssertionError("Unexpected type instance " + type + " of class " + type.getClass().getName());
      }
   }

   private static Type resolveTypeVariables(Type type, Function<TypeVariable<?>, Type> resolver) {
      if (type instanceof Class) {
         return type;
      } else if (type instanceof GenericArrayType arrayType) {
         Type originalComponentType = arrayType.getGenericComponentType();
         Type newComponentType = resolveTypeVariables(originalComponentType, resolver);
         return (Type)(originalComponentType.equals(newComponentType) ? arrayType : new ComponentTypeHelper.GenericArrayTypeImpl(newComponentType));
      } else if (type instanceof ParameterizedType parameterizedType) {
         Type originalRawType = parameterizedType.getRawType();
         Type newRawType = resolveTypeVariables(originalRawType, resolver);
         Type originalOwnerType = parameterizedType.getOwnerType();
         Type newOwnerType = originalOwnerType == null ? null : resolveTypeVariables(originalOwnerType, resolver);
         Type[] originalTypeArguments = parameterizedType.getActualTypeArguments();
         Type[] newTypeArguments = new Type[originalTypeArguments.length];

         for (int i = 0; i < originalTypeArguments.length; i++) {
            newTypeArguments[i] = resolveTypeVariables(originalTypeArguments[i], resolver);
         }

         return (Type)(originalRawType.equals(newRawType)
               && Objects.equals(originalOwnerType, newOwnerType)
               && Arrays.equals((Object[])originalTypeArguments, (Object[])newTypeArguments)
            ? parameterizedType
            : new ComponentTypeHelper.ParameterizedTypeImpl(newRawType, newOwnerType, newTypeArguments));
      } else if (!(type instanceof WildcardType wildcardType)) {
         if (type instanceof TypeVariable<?> typeVariable) {
            return resolver.apply(typeVariable);
         } else {
            throw new AssertionError("Unexpected type instance " + type + " of class " + type.getClass().getName());
         }
      } else {
         Type[] originalLowerBounds = wildcardType.getLowerBounds();
         Type[] newLowerBounds = new Type[originalLowerBounds.length];
         Type[] originalUpperBounds = wildcardType.getUpperBounds();
         Type[] newUpperBounds = new Type[originalUpperBounds.length];

         for (int i = 0; i < originalLowerBounds.length; i++) {
            newLowerBounds[i] = resolveTypeVariables(originalLowerBounds[i], resolver);
         }

         for (int i = 0; i < originalUpperBounds.length; i++) {
            newUpperBounds[i] = resolveTypeVariables(originalUpperBounds[i], resolver);
         }

         return (Type)(Arrays.equals((Object[])originalLowerBounds, (Object[])newLowerBounds)
               && Arrays.equals((Object[])originalUpperBounds, (Object[])newUpperBounds)
            ? wildcardType
            : new ComponentTypeHelper.WildcardTypeImpl(newLowerBounds, newUpperBounds));
      }
   }

   private static Type resolveTypeVariableRaw(TypeVariable<?> toResolve) {
      Function<TypeVariable<?>, Type> resolver = new Function<TypeVariable<?>, Type>() {
         private final Set<TypeVariable<?>> visited = new HashSet<>();

         public Type apply(TypeVariable<?> toResolve) {
            Type bound = ComponentTypeHelper.getUltimateTypeVariableBound(toResolve);
            return (Type)(this.visited.add(toResolve) ? ComponentTypeHelper.resolveTypeVariables(bound, this) : ComponentTypeHelper.getRawType(bound));
         }
      };
      return resolveTypeVariables(toResolve, resolver);
   }

   private static Map<TypeVariable<?>, Type> getResolvedTypeArguments(TypeVariable<?>[] typeVariables, Type type) {
      final Map<TypeVariable<?>, Type> resolvedTypeArguments = new HashMap<>();
      if (!(type instanceof Class)) {
         if (type instanceof ParameterizedType parameterizedType) {
            Type[] typeArguments = parameterizedType.getActualTypeArguments();
            Set<TypeVariable<?>> wildcardsToResolve = new LinkedHashSet<>();

            for (int i = 0; i < typeArguments.length; i++) {
               Type typeArgument = typeArguments[i];
               TypeVariable<?> typeVariable = typeVariables[i];
               if (typeArgument instanceof WildcardType) {
                  WildcardType wildcardType = (WildcardType)typeArgument;
                  Type upperBound = wildcardType.getUpperBounds()[0];
                  if (upperBound != Object.class) {
                     resolvedTypeArguments.put(typeVariable, resolveTypeVariables(upperBound, toResolve -> resolveTypeVariableRaw(toResolve)));
                  } else {
                     wildcardsToResolve.add(typeVariable);
                  }
               } else {
                  resolvedTypeArguments.put(typeVariable, resolveTypeVariables(typeArgument, toResolve -> resolveTypeVariableRaw(toResolve)));
               }
            }

            Function<TypeVariable<?>, Type> wildcardResolver = new Function<TypeVariable<?>, Type>() {
               public Type apply(TypeVariable<?> toResolve) {
                  if (resolvedTypeArguments.containsKey(toResolve)) {
                     Type resolved = resolvedTypeArguments.get(toResolve);
                     return (Type)(resolved == null ? ComponentTypeHelper.getRawType(toResolve) : resolved);
                  } else {
                     resolvedTypeArguments.put(toResolve, null);
                     Type bound = toResolve.getBounds()[0];
                     Type resolved = ComponentTypeHelper.resolveTypeVariables(bound, this);
                     resolvedTypeArguments.put(toResolve, resolved);
                     return resolved;
                  }
               }
            };

            for (TypeVariable<?> typeVariable : wildcardsToResolve) {
               if (!resolvedTypeArguments.containsKey(typeVariable)) {
                  wildcardResolver.apply(typeVariable);
               }
            }

            return resolvedTypeArguments;
         } else {
            throw new AssertionError("Unexpected type instance " + type + " of class " + type.getClass().getName());
         }
      } else {
         for (TypeVariable<?> typeVariablex : typeVariables) {
            resolvedTypeArguments.put(typeVariablex, resolveTypeVariableRaw(typeVariablex));
         }

         return resolvedTypeArguments;
      }
   }

   public static Type[] resolveComponentTypes(TypeToken<?> recordContext, Type[] componentTypes) {
      TypeVariable<?>[] typeVariables = recordContext.getRawType().getTypeParameters();
      if (typeVariables.length == 0) {
         return componentTypes;
      } else {
         Type recordContextType = recordContext.getType();
         if (recordContextType instanceof WildcardType wildcard) {
            recordContextType = wildcard.getUpperBounds()[0];
         }

         if (recordContextType instanceof TypeVariable<?> typeVariable) {
            recordContextType = getUltimateTypeVariableBound(typeVariable);
         }

         Map<TypeVariable<?>, Type> typeArguments = getResolvedTypeArguments(typeVariables, recordContextType);
         Type[] resolvedComponentTypes = new Type[componentTypes.length];

         for (int i = 0; i < resolvedComponentTypes.length; i++) {
            resolvedComponentTypes[i] = resolveTypeVariables(componentTypes[i], typeArguments::get);
         }

         return resolvedComponentTypes;
      }
   }

   static class GenericArrayTypeImpl implements GenericArrayType {
      private final Type componentType;

      GenericArrayTypeImpl(Type componentType) {
         this.componentType = Objects.requireNonNull(componentType);
      }

      @Override
      public Type getGenericComponentType() {
         return this.componentType;
      }

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else {
            return obj instanceof GenericArrayType other ? Objects.equals(this.componentType, other.getGenericComponentType()) : false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hashCode(this.componentType);
      }

      @Override
      public String toString() {
         return this.componentType.getTypeName() + "[]";
      }
   }

   static class ParameterizedTypeImpl implements ParameterizedType {
      private final Type rawType;
      private final Type ownerType;
      private final Type[] typeArguments;

      ParameterizedTypeImpl(Type rawType, Type ownerType, Type[] typeArguments) {
         this.rawType = Objects.requireNonNull(rawType);
         this.ownerType = ownerType;
         this.typeArguments = (Type[])typeArguments.clone();
      }

      @Override
      public Type getRawType() {
         return this.rawType;
      }

      @Override
      public Type getOwnerType() {
         return this.ownerType;
      }

      @Override
      public Type[] getActualTypeArguments() {
         return (Type[])this.typeArguments.clone();
      }

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else {
            return !(obj instanceof ParameterizedType other)
               ? false
               : Objects.equals(this.ownerType, other.getOwnerType())
                  && Objects.equals(this.rawType, other.getRawType())
                  && Arrays.equals((Object[])this.typeArguments, (Object[])other.getActualTypeArguments());
         }
      }

      @Override
      public int hashCode() {
         return Arrays.hashCode((Object[])this.typeArguments) ^ Objects.hashCode(this.ownerType) ^ Objects.hashCode(this.rawType);
      }

      @Override
      public String toString() {
         StringBuilder sb = new StringBuilder();
         if (this.ownerType != null) {
            sb.append(this.ownerType.getTypeName()).append('$');
            if (this.rawType instanceof Class<?> c) {
               sb.append(c.getSimpleName());
            } else {
               sb.append(this.rawType.getTypeName());
            }
         } else {
            sb.append(this.rawType.getTypeName());
         }

         StringJoiner typeArgumentsJoiner = new StringJoiner(", ", "<", ">");
         typeArgumentsJoiner.setEmptyValue("");

         for (Type typeArgument : this.typeArguments) {
            typeArgumentsJoiner.add(typeArgument.getTypeName());
         }

         sb.append(typeArgumentsJoiner.toString());
         return sb.toString();
      }
   }

   static class WildcardTypeImpl implements WildcardType {
      private final Type[] lowerBounds;
      private final Type[] upperBounds;

      WildcardTypeImpl(Type[] lowerBounds, Type[] upperBounds) {
         lowerBounds = (Type[])lowerBounds.clone();
         upperBounds = (Type[])upperBounds.clone();
         if (upperBounds.length == 0) {
            throw new IllegalArgumentException("At least Object is required as upper bound");
         } else if (lowerBounds.length <= 0 || upperBounds.length == 1 && upperBounds[0] == Object.class) {
            this.lowerBounds = lowerBounds;
            this.upperBounds = upperBounds;
         } else {
            throw new IllegalArgumentException(
               "Malformed bounds: lower=" + Arrays.toString((Object[])lowerBounds) + ", upper=" + Arrays.toString((Object[])upperBounds)
            );
         }
      }

      @Override
      public Type[] getLowerBounds() {
         return (Type[])this.lowerBounds.clone();
      }

      @Override
      public Type[] getUpperBounds() {
         return (Type[])this.upperBounds.clone();
      }

      @Override
      public boolean equals(Object obj) {
         if (obj == this) {
            return true;
         } else {
            return !(obj instanceof WildcardType other)
               ? false
               : Arrays.equals((Object[])this.lowerBounds, (Object[])other.getLowerBounds())
                  && Arrays.equals((Object[])this.upperBounds, (Object[])other.getUpperBounds());
         }
      }

      @Override
      public int hashCode() {
         return Arrays.hashCode((Object[])this.lowerBounds) ^ Arrays.hashCode((Object[])this.upperBounds);
      }

      @Override
      public String toString() {
         StringBuilder sb = new StringBuilder();
         Type[] bounds;
         if (this.lowerBounds.length > 0) {
            sb.append("? super ");
            bounds = this.lowerBounds;
         } else {
            if (this.upperBounds.length == 1 && this.upperBounds[0] == Object.class) {
               return "?";
            }

            sb.append("? extends ");
            bounds = this.upperBounds;
         }

         StringJoiner boundsJoiner = new StringJoiner(" & ");

         for (Type bound : bounds) {
            boundsJoiner.add(bound.getTypeName());
         }

         sb.append(boundsJoiner.toString());
         return sb.toString();
      }
   }
}
