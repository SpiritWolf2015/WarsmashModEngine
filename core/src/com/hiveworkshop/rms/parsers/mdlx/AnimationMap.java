package com.hiveworkshop.rms.parsers.mdlx;

import java.util.HashMap;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;

/** 从 MDX 动画标签到对应 MDL token 及实现对象的映射。基于 Chananya Freiman 的成果。
 */
public enum AnimationMap {
	// Layer
	/** 层纹理 ID
	 */
	KMTF(MdlUtils.TOKEN_TEXTURE_ID, MdlxTimelineDescriptor.UINT32_TIMELINE),
	/** 层透明度
	 */
	KMTA(MdlUtils.TOKEN_ALPHA, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 层自发光增益
	 */
	KMTE("EmissiveGain", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 层菲涅尔颜色
	 */
	KFC3("FresnelColor", MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 层菲涅尔不透明度
	 */
	KFCA("FresnelOpacity", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 层菲涅尔队伍颜色
	 */
	KFTC("FresnelTeamColor", MdlxTimelineDescriptor.UINT32_TIMELINE),
	// TextureAnimation
	/** 纹理动画平移
	 */
	KTAT(MdlUtils.TOKEN_TRANSLATION, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 纹理动画旋转
	 */
	KTAR(MdlUtils.TOKEN_ROTATION, MdlxTimelineDescriptor.VECTOR4_TIMELINE),
	/** 纹理动画缩放
	 */
	KTAS(MdlUtils.TOKEN_SCALING, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	// GeosetAnimation
	/** Geoset 动画透明度
	 */
	KGAO(MdlUtils.TOKEN_ALPHA, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** Geoset 动画颜色
	 */
	KGAC(MdlUtils.TOKEN_COLOR, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	// Light
	/** 光照衰减起点
	 */
	KLAS(MdlUtils.TOKEN_ATTENUATION_START, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 光照衰减终点
	 */
	KLAE(MdlUtils.TOKEN_ATTENUATION_END, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 光照颜色
	 */
	KLAC(MdlUtils.TOKEN_COLOR, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 光照强度
	 */
	KLAI(MdlUtils.TOKEN_INTENSITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 环境光强度
	 */
	KLBI(MdlUtils.TOKEN_AMB_INTENSITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 环境光颜色
	 */
	KLBC(MdlUtils.TOKEN_AMB_COLOR, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 光照可见性
	 */
	KLAV(MdlUtils.TOKEN_VISIBILITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// Attachment
	/** attachment 可见性
	 */
	KATV(MdlUtils.TOKEN_VISIBILITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// ParticleEmitter
	/** 粒子发射器发射速率
	 */
	KPEE(MdlUtils.TOKEN_EMISSION_RATE, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器重力
	 */
	KPEG(MdlUtils.TOKEN_GRAVITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器经度
	 */
	KPLN(MdlUtils.TOKEN_LONGITUDE, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器纬度
	 */
	KPLT(MdlUtils.TOKEN_LATITUDE, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器寿命
	 */
	KPEL(MdlUtils.TOKEN_LIFE_SPAN, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器初速度
	 */
	KPES(MdlUtils.TOKEN_INIT_VELOCITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器可见性
	 */
	KPEV(MdlUtils.TOKEN_VISIBILITY, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// ParticleEmitter2
	/** 粒子发射器 2 速度
	 */
	KP2S("Speed", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 变化量
	 */
	KP2R("Variation", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 纬度
	 */
	KP2L("Latitude", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 重力
	 */
	KP2G("Gravity", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 发射速率
	 */
	KP2E("EmissionRate", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 长度
	 */
	KP2N("Length", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 宽度
	 */
	KP2W("Width", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 粒子发射器 2 可见性
	 */
	KP2V("Visibility", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// ParticleEmitterCorn
	/** 爆米花发射器透明度
	 */
	KPPA("Alpha", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 爆米花发射器颜色
	 */
	KPPC("Color", MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 爆米花发射器发射速率
	 */
	KPPE("EmissionRate", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 爆米花发射器寿命
	 */
	KPPL("LifeSpan", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 爆米花发射器速度
	 */
	KPPS("Speed", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 爆米花发射器可见性
	 */
	KPPV("Visibility", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// RibbonEmitter
	/** 飘带发射器上方高度
	 */
	KRHA("HeightAbove", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 飘带发射器下方高度
	 */
	KRHB("HeightBelow", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 飘带发射器透明度
	 */
	KRAL("Alpha", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	/** 飘带发射器颜色
	 */
	KRCO("Color", MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 飘带发射器纹理槽
	 */
	KRTX("TextureSlot", MdlxTimelineDescriptor.UINT32_TIMELINE),
	/** 飘带发射器可见性
	 */
	KRVS("Visibility", MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// Camera
	/** 相机源平移
	 */
	KCTR(MdlUtils.TOKEN_TRANSLATION, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 相机目标平移
	 */
	KTTR(MdlUtils.TOKEN_TRANSLATION, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 相机源旋转
	 */
	KCRL(MdlUtils.TOKEN_ROTATION, MdlxTimelineDescriptor.FLOAT_TIMELINE),
	// GenericObject
	/** 泛型对象平移
	 */
	KGTR(MdlUtils.TOKEN_TRANSLATION, MdlxTimelineDescriptor.VECTOR3_TIMELINE),
	/** 泛型对象旋转
	 */
	KGRT(MdlUtils.TOKEN_ROTATION, MdlxTimelineDescriptor.VECTOR4_TIMELINE),
	/** 泛型对象缩放
	 */
	KGSC(MdlUtils.TOKEN_SCALING, MdlxTimelineDescriptor.VECTOR3_TIMELINE);

	private final String mdlToken;
	private final MdlxTimelineDescriptor implementation;
	private final War3ID war3id;

	AnimationMap(final String mdlToken, final MdlxTimelineDescriptor implementation) {
		this.mdlToken = mdlToken;
		this.implementation = implementation;
		this.war3id = War3ID.fromString(name());
	}

	public String getMdlToken() {
		return this.mdlToken;
	}

	public MdlxTimelineDescriptor getImplementation() {
		return this.implementation;
	}

	public War3ID getWar3id() {
		return this.war3id;
	}

	public static final Map<War3ID, AnimationMap> ID_TO_TAG = new HashMap<>();

	static {
		for (final AnimationMap tag : AnimationMap.values()) {
			ID_TO_TAG.put(tag.getWar3id(), tag);
		}
	}
}
