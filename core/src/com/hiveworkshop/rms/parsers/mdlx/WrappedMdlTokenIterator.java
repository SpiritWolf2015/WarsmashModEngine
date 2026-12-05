package com.hiveworkshop.rms.parsers.mdlx;
import static com.hiveworkshop.rms.parsers.mdlx.MdlxGenericObject.*;

import java.util.Iterator;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxTimeline;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

	 final class WrappedMdlTokenIterator implements Iterator<String> {
		final Iterator<String> delegate;
		final MdlxGenericObject updatingObject;
		final MdlTokenInputStream stream;
		String next;
		boolean hasLoaded = false;

		public WrappedMdlTokenIterator(final Iterator<String> delegate, final MdlxGenericObject updatingObject,
				final MdlTokenInputStream stream) {
			this.delegate = delegate;
			this.updatingObject = updatingObject;
			this.stream = stream;
		}

		@Override
		public boolean hasNext() {
			if (this.delegate.hasNext()) {
				this.next = this.read();
				this.hasLoaded = true;
				return this.next != null;
			}
			return false;
		}

		@Override
		public String next() {
			if (!this.hasLoaded) {
				this.next = this.read();
			}
			this.hasLoaded = false;
			return this.next;
		}

		String read() {
			String token;
			InteriorParsing: do {
				token = this.delegate.next();
				if (token == null) {
					break;
				}
								{
					final Object _sw183 = token;
					final boolean _swMatched183 = ((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183))) || ((MdlUtils.TOKEN_DONT_INHERIT.equals(_sw183))) || ((MdlUtils.TOKEN_TRANSLATION.equals(_sw183))) || ((MdlUtils.TOKEN_ROTATION.equals(_sw183))) || ((MdlUtils.TOKEN_SCALING.equals(_sw183)));
					do {
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183)))) {

												this.updatingObject.objectId = Integer.parseInt(this.delegate.next());
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183)))) {

												this.updatingObject.parentId = Integer.parseInt(this.delegate.next());
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183)))) {

												this.updatingObject.flags |= 0x40;
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183)))) {

												this.updatingObject.flags |= 0x20;
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183)))) {

												this.updatingObject.flags |= 0x10;
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183)))) {

												this.updatingObject.flags |= 0x8;
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183)))) {

												this.updatingObject.flags |= 0x80;
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183))) || ((MdlUtils.TOKEN_DONT_INHERIT.equals(_sw183)))) {

												for (final String subToken : this.stream.readBlock()) {
																			{
														final Object _sw143 = subToken;
															if ((MdlUtils.TOKEN_ROTATION.equals(_sw143))) {

																							this.updatingObject.flags |= 0x4;


															}
															else if ((MdlUtils.TOKEN_TRANSLATION.equals(_sw143))) {

																							this.updatingObject.flags |= 0x1;


															}
															else if ((MdlUtils.TOKEN_SCALING.equals(_sw143))) {

																							this.updatingObject.flags |= 0x2;


															}
													}
												}
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183))) || ((MdlUtils.TOKEN_DONT_INHERIT.equals(_sw183))) || ((MdlUtils.TOKEN_TRANSLATION.equals(_sw183)))) {

												this.updatingObject.readTimeline(this.stream, AnimationMap.KGTR);
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183))) || ((MdlUtils.TOKEN_DONT_INHERIT.equals(_sw183))) || ((MdlUtils.TOKEN_TRANSLATION.equals(_sw183))) || ((MdlUtils.TOKEN_ROTATION.equals(_sw183)))) {

												this.updatingObject.readTimeline(this.stream, AnimationMap.KGRT);
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183))) || ((MdlUtils.TOKEN_DONT_INHERIT.equals(_sw183))) || ((MdlUtils.TOKEN_TRANSLATION.equals(_sw183))) || ((MdlUtils.TOKEN_ROTATION.equals(_sw183))) || ((MdlUtils.TOKEN_SCALING.equals(_sw183)))) {

												this.updatingObject.readTimeline(this.stream, AnimationMap.KGSC);
												token = null;
												break;

						}
						if (((MdlUtils.TOKEN_OBJECTID.equals(_sw183))) || ((MdlUtils.TOKEN_PARENT.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Z.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_Y.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED_LOCK_X.equals(_sw183))) || ((MdlUtils.TOKEN_BILLBOARDED.equals(_sw183))) || ((MdlUtils.TOKEN_CAMERA_ANCHORED.equals(_sw183))) || ((MdlUtils.TOKEN_DONT_INHERIT.equals(_sw183))) || ((MdlUtils.TOKEN_TRANSLATION.equals(_sw183))) || ((MdlUtils.TOKEN_ROTATION.equals(_sw183))) || ((MdlUtils.TOKEN_SCALING.equals(_sw183))) || !_swMatched183) {

												break InteriorParsing;

						}
					} while (false);
				}
			}
			while (this.delegate.hasNext());
			return token;
		}

	}
