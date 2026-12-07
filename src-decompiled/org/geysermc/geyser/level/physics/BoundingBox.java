package org.geysermc.geyser.level.physics;

import lombok.Generated;
import org.cloudburstmc.math.vector.Vector3d;

public class BoundingBox implements Cloneable {
   private static final double EPSILON = 1.0E-7;
   private double middleX;
   private double middleY;
   private double middleZ;
   private double sizeX;
   private double sizeY;
   private double sizeZ;

   public BoundingBox(Vector3d position, double sizeX, double sizeY, double sizeZ) {
      this.middleX = position.getX();
      this.middleY = position.getY();
      this.middleZ = position.getZ();
      this.sizeX = sizeX;
      this.sizeY = sizeY;
      this.sizeZ = sizeZ;
   }

   public void translate(double x, double y, double z) {
      this.middleX += x;
      this.middleY += y;
      this.middleZ += z;
   }

   public void extend(double x, double y, double z) {
      this.middleX += x / 2.0;
      this.middleY += y / 2.0;
      this.middleZ += z / 2.0;
      this.sizeX = this.sizeX + Math.abs(x);
      this.sizeY = this.sizeY + Math.abs(y);
      this.sizeZ = this.sizeZ + Math.abs(z);
   }

   public void scale(double x, double y, double z) {
      this.sizeX *= x;
      this.sizeY *= y;
      this.sizeZ *= z;
   }

   public void expand(double x, double y, double z) {
      this.sizeX += x;
      this.sizeY += y;
      this.sizeZ += z;
   }

   public void translate(Vector3d translate) {
      this.translate(translate.getX(), translate.getY(), translate.getZ());
   }

   public void extend(Vector3d extend) {
      this.extend(extend.getX(), extend.getY(), extend.getZ());
   }

   public void expand(double expand) {
      this.expand(expand, expand, expand);
   }

   public boolean checkIntersection(double offsetX, double offsetY, double offsetZ, BoundingBox otherBox) {
      return Math.abs(this.middleX + offsetX - otherBox.getMiddleX()) * 2.0 < this.sizeX + otherBox.getSizeX()
         && Math.abs(this.middleY + offsetY - otherBox.getMiddleY()) * 2.0 < this.sizeY + otherBox.getSizeY()
         && Math.abs(this.middleZ + offsetZ - otherBox.getMiddleZ()) * 2.0 < this.sizeZ + otherBox.getSizeZ();
   }

   public boolean checkIntersection(Vector3d offset, BoundingBox otherBox) {
      return this.checkIntersection(offset.getX(), offset.getY(), offset.getZ(), otherBox);
   }

   public boolean checkIntersection(BoundingBox otherBox) {
      return this.checkIntersection(0.0, 0.0, 0.0, otherBox);
   }

   public Vector3d getMin() {
      double x = this.middleX - this.sizeX / 2.0;
      double y = this.middleY - this.sizeY / 2.0;
      double z = this.middleZ - this.sizeZ / 2.0;
      return Vector3d.from(x, y, z);
   }

   public double getMin(Axis axis) {
      return switch (axis) {
         case X -> this.middleX - this.sizeX / 2.0;
         case Y -> this.middleY - this.sizeY / 2.0;
         case Z -> this.middleZ - this.sizeZ / 2.0;
      };
   }

   public Vector3d getMax() {
      double x = this.middleX + this.sizeX / 2.0;
      double y = this.middleY + this.sizeY / 2.0;
      double z = this.middleZ + this.sizeZ / 2.0;
      return Vector3d.from(x, y, z);
   }

   public double getMax(Axis axis) {
      return switch (axis) {
         case X -> this.middleX + this.sizeX / 2.0;
         case Y -> this.middleY + this.sizeY / 2.0;
         case Z -> this.middleZ + this.sizeZ / 2.0;
      };
   }

   public Vector3d getBottomCenter() {
      return Vector3d.from(this.middleX, this.middleY - this.sizeY / 2.0, this.middleZ);
   }

   private boolean checkOverlapInAxis(double xOffset, double yOffset, double zOffset, BoundingBox otherBox, Axis axis) {
      return switch (axis) {
         case X -> this.sizeX + otherBox.getSizeX() - Math.abs(this.middleX + xOffset - otherBox.getMiddleX()) * 2.0 > 1.0E-7;
         case Y -> this.sizeY + otherBox.getSizeY() - Math.abs(this.middleY + yOffset - otherBox.getMiddleY()) * 2.0 > 1.0E-7;
         case Z -> this.sizeZ + otherBox.getSizeZ() - Math.abs(this.middleZ + zOffset - otherBox.getMiddleZ()) * 2.0 > 1.0E-7;
      };
   }

   public void pushOutOfBoundingBox(BoundingBox playerBox, Direction direction, double maxPushTolerance) {
      switch (direction) {
         case NORTH:
            double distancexxxxx = this.getMin(Axis.Z) - playerBox.getMax(Axis.Z);
            if (Math.abs(distancexxxxx) < maxPushTolerance) {
               playerBox.translate(0.0, 0.0, distancexxxxx);
            }
            break;
         case SOUTH:
            double distancexxxx = this.getMax(Axis.Z) - playerBox.getMin(Axis.Z);
            if (Math.abs(distancexxxx) < maxPushTolerance) {
               playerBox.translate(0.0, 0.0, distancexxxx);
            }
            break;
         case EAST:
            double distancexxx = this.getMax(Axis.X) - playerBox.getMin(Axis.X);
            if (Math.abs(distancexxx) < maxPushTolerance) {
               playerBox.translate(distancexxx, 0.0, 0.0);
            }
            break;
         case WEST:
            double distancexx = this.getMin(Axis.X) - playerBox.getMax(Axis.X);
            if (Math.abs(distancexx) < maxPushTolerance) {
               playerBox.translate(distancexx, 0.0, 0.0);
            }
            break;
         case UP:
            double distancex = this.getMax(Axis.Y) - playerBox.getMin(Axis.Y);
            if (Math.abs(distancex) < maxPushTolerance) {
               playerBox.translate(0.0, distancex, 0.0);
            }
            break;
         case DOWN:
            double distance = this.getMin(Axis.Y) - playerBox.getMax(Axis.Y);
            if (Math.abs(distance) < maxPushTolerance) {
               playerBox.translate(0.0, distance, 0.0);
            }
      }
   }

   public double getMaxOffset(double xOffset, double yOffset, double zOffset, BoundingBox otherBoundingBox, Axis axis, double offset) {
      for (Axis a : Axis.VALUES) {
         if (a != axis && !this.checkOverlapInAxis(xOffset, yOffset, zOffset, otherBoundingBox, a)) {
            return offset;
         }
      }

      if (offset > 0.0) {
         double min = axis.choose(this.getMin().add(xOffset, yOffset, zOffset));
         double max = axis.choose(otherBoundingBox.getMax());
         if (min - max >= -2.0E-5) {
            offset = Math.min(min - max, offset);
         }
      } else if (offset < 0.0) {
         double min = axis.choose(otherBoundingBox.getMin());
         double max = axis.choose(this.getMax().add(xOffset, yOffset, zOffset));
         if (min - max >= -2.0E-5) {
            offset = Math.max(max - min, offset);
         }
      }

      return offset;
   }

   public double getIntersectionSize(BoundingBox otherBoundingBox, Direction side) {
      return switch (side) {
         case NORTH -> this.getMax().getZ() - otherBoundingBox.getMin().getZ();
         case SOUTH -> otherBoundingBox.getMax().getZ() - this.getMin().getZ();
         case EAST -> otherBoundingBox.getMax().getX() - this.getMin().getX();
         case WEST -> this.getMax().getX() - otherBoundingBox.getMin().getX();
         case UP -> otherBoundingBox.getMax().getY() - this.getMin().getY();
         case DOWN -> this.getMax().getY() - otherBoundingBox.getMin().getY();
      };
   }

   public boolean isEmpty() {
      return this.getMax(Axis.X) - this.getMin(Axis.X) < 1.0E-7
         || this.getMax(Axis.Y) - this.getMin(Axis.Y) < 1.0E-7
         || this.getMax(Axis.Z) - this.getMin(Axis.Z) < 1.0E-7;
   }

   public BoundingBox clone() {
      try {
         BoundingBox clone = (BoundingBox)super.clone();
         clone.middleX = this.middleX;
         clone.middleY = this.middleY;
         clone.middleZ = this.middleZ;
         clone.sizeX = this.sizeX;
         clone.sizeY = this.sizeY;
         clone.sizeZ = this.sizeZ;
         return clone;
      } catch (CloneNotSupportedException var2) {
         throw var2;
      }
   }

   @Generated
   public double getMiddleX() {
      return this.middleX;
   }

   @Generated
   public double getMiddleY() {
      return this.middleY;
   }

   @Generated
   public double getMiddleZ() {
      return this.middleZ;
   }

   @Generated
   public double getSizeX() {
      return this.sizeX;
   }

   @Generated
   public double getSizeY() {
      return this.sizeY;
   }

   @Generated
   public double getSizeZ() {
      return this.sizeZ;
   }

   @Generated
   public void setMiddleX(final double middleX) {
      this.middleX = middleX;
   }

   @Generated
   public void setMiddleY(final double middleY) {
      this.middleY = middleY;
   }

   @Generated
   public void setMiddleZ(final double middleZ) {
      this.middleZ = middleZ;
   }

   @Generated
   public void setSizeX(final double sizeX) {
      this.sizeX = sizeX;
   }

   @Generated
   public void setSizeY(final double sizeY) {
      this.sizeY = sizeY;
   }

   @Generated
   public void setSizeZ(final double sizeZ) {
      this.sizeZ = sizeZ;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof BoundingBox other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (Double.compare(this.getMiddleX(), other.getMiddleX()) != 0) {
         return false;
      } else if (Double.compare(this.getMiddleY(), other.getMiddleY()) != 0) {
         return false;
      } else if (Double.compare(this.getMiddleZ(), other.getMiddleZ()) != 0) {
         return false;
      } else if (Double.compare(this.getSizeX(), other.getSizeX()) != 0) {
         return false;
      } else {
         return Double.compare(this.getSizeY(), other.getSizeY()) != 0 ? false : Double.compare(this.getSizeZ(), other.getSizeZ()) == 0;
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof BoundingBox;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      long $middleX = Double.doubleToLongBits(this.getMiddleX());
      result = result * 59 + (int)($middleX >>> 32 ^ $middleX);
      long $middleY = Double.doubleToLongBits(this.getMiddleY());
      result = result * 59 + (int)($middleY >>> 32 ^ $middleY);
      long $middleZ = Double.doubleToLongBits(this.getMiddleZ());
      result = result * 59 + (int)($middleZ >>> 32 ^ $middleZ);
      long $sizeX = Double.doubleToLongBits(this.getSizeX());
      result = result * 59 + (int)($sizeX >>> 32 ^ $sizeX);
      long $sizeY = Double.doubleToLongBits(this.getSizeY());
      result = result * 59 + (int)($sizeY >>> 32 ^ $sizeY);
      long $sizeZ = Double.doubleToLongBits(this.getSizeZ());
      return result * 59 + (int)($sizeZ >>> 32 ^ $sizeZ);
   }

   @Generated
   @Override
   public String toString() {
      return "BoundingBox(middleX="
         + this.getMiddleX()
         + ", middleY="
         + this.getMiddleY()
         + ", middleZ="
         + this.getMiddleZ()
         + ", sizeX="
         + this.getSizeX()
         + ", sizeY="
         + this.getSizeY()
         + ", sizeZ="
         + this.getSizeZ()
         + ")";
   }

   @Generated
   public BoundingBox(final double middleX, final double middleY, final double middleZ, final double sizeX, final double sizeY, final double sizeZ) {
      this.middleX = middleX;
      this.middleY = middleY;
      this.middleZ = middleZ;
      this.sizeX = sizeX;
      this.sizeY = sizeY;
      this.sizeZ = sizeZ;
   }
}
