package org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.booleans;

import java.util.Spliterator.OfPrimitive;
import java.util.function.Consumer;

public interface BooleanSpliterator extends OfPrimitive<Boolean, BooleanConsumer, BooleanSpliterator> {
   @Deprecated
   @Override
   default boolean tryAdvance(Consumer<? super Boolean> action) {
      return this.tryAdvance(action instanceof BooleanConsumer ? (BooleanConsumer)action : action::accept);
   }

   @Deprecated
   @Override
   default void forEachRemaining(Consumer<? super Boolean> action) {
      this.forEachRemaining(action instanceof BooleanConsumer ? (BooleanConsumer)action : action::accept);
   }

   default long skip(long n) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.NullPointerException: Cannot read field "parameterTypes" because the return value of "org.jetbrains.java.decompiler.struct.StructMethod.getSignature()" is null
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.getInferredExprType(InvocationExprent.java:472)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1063)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:902)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:745)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.toJava(FunctionExprent.java:589)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.DoStatement.toJava(DoStatement.java:121)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:833)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:833)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:261)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
      //   at org.jetbrains.java.decompiler.main.ClassWriter.writeMethod(ClassWriter.java:1283)
      //
      // Bytecode:
      // 00: lload 1
      // 01: lconst_0
      // 02: lcmp
      // 03: ifge 21
      // 06: new java/lang/IllegalArgumentException
      // 09: dup
      // 0a: new java/lang/StringBuilder
      // 0d: dup
      // 0e: invokespecial java/lang/StringBuilder.<init> ()V
      // 11: ldc "Argument must be nonnegative: "
      // 13: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 16: lload 1
      // 17: invokevirtual java/lang/StringBuilder.append (J)Ljava/lang/StringBuilder;
      // 1a: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 1d: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 20: athrow
      // 21: lload 1
      // 22: lstore 3
      // 23: lload 3
      // 24: dup2
      // 25: lconst_1
      // 26: lsub
      // 27: lstore 3
      // 28: lconst_0
      // 29: lcmp
      // 2a: ifeq 3e
      // 2d: aload 0
      // 2e: invokedynamic accept ()Lorg/geysermc/geyser/platform/spigot/shaded/it/unimi/dsi/fastutil/booleans/BooleanConsumer; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Z)V, org/geysermc/geyser/platform/spigot/shaded/it/unimi/dsi/fastutil/booleans/BooleanSpliterator.lambda$skip$0 (Z)V, (Z)V ]
      // 33: invokeinterface org/geysermc/geyser/platform/spigot/shaded/it/unimi/dsi/fastutil/booleans/BooleanSpliterator.tryAdvance (Ljava/lang/Object;)Z 2
      // 38: ifeq 3e
      // 3b: goto 23
      // 3e: lload 1
      // 3f: lload 3
      // 40: lsub
      // 41: lconst_1
      // 42: lsub
      // 43: lreturn
   }

   BooleanSpliterator trySplit();

   default BooleanComparator getComparator() {
      throw new IllegalStateException();
   }
}
