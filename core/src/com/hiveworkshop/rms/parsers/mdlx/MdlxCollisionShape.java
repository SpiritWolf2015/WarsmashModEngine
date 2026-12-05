package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

public class MdlxCollisionShape extends MdlxGenericObject {


	public MdlxCollisionShapeType2 type = MdlxCollisionShapeType2.SPHERE;
	public final float[][] vertices = { new float[3], new float[3] };
	public float boundsRadius = 0;

	public MdlxCollisionShape() {
		super(0x2000);
	}

	@Override
	public void readMdx(final BinaryReader reader, final int version) {
		super.readMdx(reader, version);

		this.type = MdlxCollisionShapeType2.from(reader.readInt32());
		reader.readFloat32Array(this.vertices[0]);

		if (this.type != MdlxCollisionShapeType2.SPHERE) {
			reader.readFloat32Array(this.vertices[1]);
		}

		if ((this.type == MdlxCollisionShapeType2.SPHERE) || (this.type == MdlxCollisionShapeType2.CYLINDER)) {
			this.boundsRadius = reader.readFloat32();
		}
	}

	@Override
	public void writeMdx(final BinaryWriter writer, final int version) {
		super.writeMdx(writer, version);

		writer.writeInt32(this.type.ordinal());
		writer.writeFloat32Array(this.vertices[0]);

		if (this.type != MdlxCollisionShapeType2.SPHERE) {
			writer.writeFloat32Array(this.vertices[1]);
		}

		if ((this.type == MdlxCollisionShapeType2.SPHERE) || (this.type == MdlxCollisionShapeType2.CYLINDER)) {
			writer.writeFloat32(this.boundsRadius);
		}
	}

	@Override
	public void readMdl(final MdlTokenInputStream stream, final int version) {
		for (final String token : super.readMdlGeneric(stream)) {
						{
				final Object _sw142 = token;
					if ((MdlUtils.TOKEN_BOX.equals(_sw142))) {

										this.type = MdlxCollisionShapeType2.BOX;


					}
					else if ((MdlUtils.TOKEN_PLANE.equals(_sw142))) {

										this.type = MdlxCollisionShapeType2.PLANE;


					}
					else if ((MdlUtils.TOKEN_SPHERE.equals(_sw142))) {

										this.type = MdlxCollisionShapeType2.SPHERE;


					}
					else if ((MdlUtils.TOKEN_CYLINDER.equals(_sw142))) {

										this.type = MdlxCollisionShapeType2.CYLINDER;


					}
					else if ((MdlUtils.TOKEN_VERTICES.equals(_sw142))) {
						 {
										final int count = stream.readInt();
										stream.read(); // {
										stream.readFloatArray(this.vertices[0]);
										if (count == 2) {
											stream.readFloatArray(this.vertices[1]);
										}
										stream.read(); // }
									}


					}
					else if ((MdlUtils.TOKEN_BOUNDSRADIUS.equals(_sw142))) {

										this.boundsRadius = stream.readFloat();


					}
					else {

										throw new RuntimeException("Unknown token in CollisionShape " + this.name + ": " + token);

					}
			}
		}
	}

	@Override
	public void writeMdl(final MdlTokenOutputStream stream, final int version) {
		stream.startObjectBlock(MdlUtils.TOKEN_COLLISION_SHAPE, this.name);
		writeGenericHeader(stream);
		final String type;
		int vertices = 2;
				{
			final Object _sw141 = this.type;
				if ((((Enum<?>) _sw141).name().equals("BOX"))) {

								type = MdlUtils.TOKEN_BOX;


				}
				else if ((((Enum<?>) _sw141).name().equals("PLANE"))) {

								type = MdlUtils.TOKEN_PLANE;


				}
				else if ((((Enum<?>) _sw141).name().equals("SPHERE"))) {
					 {
								type = MdlUtils.TOKEN_SPHERE;
								vertices = 1;
							}


				}
				else if ((((Enum<?>) _sw141).name().equals("CYLINDER"))) {

								type = MdlUtils.TOKEN_CYLINDER;


				}
				else {

								throw new IllegalStateException("Invalid type in CollisionShape " + this.name + ": " + this.type);

				}
		}

		stream.writeFlag(type);
		stream.startBlock(MdlUtils.TOKEN_VERTICES, vertices);
		stream.writeFloatArray(this.vertices[0]);
		if (vertices == 2) {
			stream.writeFloatArray(this.vertices[1]);
		}
		stream.endBlock();

		if (this.type.boundsRadius) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_BOUNDSRADIUS, this.boundsRadius);
		}

		writeGenericTimelines(stream);
		stream.endBlock();
	}

	@Override
	public long getByteLength(final int version) {
		long size = 16 + super.getByteLength(version);

		if (this.type != MdlxCollisionShapeType2.SPHERE) {
			size += 12;
		}

		if ((this.type == MdlxCollisionShapeType2.SPHERE) || (this.type == MdlxCollisionShapeType2.CYLINDER)) {
			size += 4;
		}

		return size;
	}

	public MdlxCollisionShapeType2 getType() {
		return this.type;
	}

	public float[][] getVertices() {
		return this.vertices;
	}

	public float getBoundsRadius() {
		return this.boundsRadius;
	}

	public void setType(final MdlxCollisionShapeType2 type) {
		this.type = type;
	}

	public void setBoundsRadius(final float boundsRadius) {
		this.boundsRadius = boundsRadius;
	}
}
