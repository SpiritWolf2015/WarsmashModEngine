package com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import org.junit.jupiter.api.Test;

/** 职责：验证技能与 Buff 的 UI 值对象 getter 及 tryGet 三分支索引回退。 */
public class RenderAbilityUIContractTest {

	private static IconUI icon(final String tip) {
		return new IconUI(null, null, 1, 2, tip, tip + "uber", 'a');
	}

	private static EffectAttachmentUI effect(final String path) {
		final List<String> points = new ArrayList<>();
		points.add("origin");
		return new EffectAttachmentUI(path, points);
	}

	private static EffectAttachmentUIMissile missile(final String path) {
		final List<String> points = new ArrayList<>();
		points.add("weapon");
		return new EffectAttachmentUIMissile(path, points, 0.25f);
	}

	@Test
	public void abilityUiGettersReturnAssembledListsAndSounds() {
		final IconUI learn = icon("learn");
		final List<IconUI> on = new ArrayList<>();
		on.add(icon("on"));
		final List<IconUI> off = new ArrayList<>();
		off.add(icon("off"));
		final List<EffectAttachmentUI> caster = new ArrayList<>();
		caster.add(effect("caster.mdx"));
		final List<EffectAttachmentUI> target = new ArrayList<>();
		target.add(effect("target.mdx"));
		final List<EffectAttachmentUI> special = new ArrayList<>();
		special.add(effect("special.mdx"));
		final List<EffectAttachmentUI> area = new ArrayList<>();
		area.add(effect("area.mdx"));
		final List<EffectAttachmentUIMissile> missiles = new ArrayList<>();
		missiles.add(missile("missile.mdx"));
		final List<War3ID> lightning = new ArrayList<>();
		lightning.add(War3ID.fromString("AFOD"));
		final AbilityUI ui = new AbilityUI(learn, on, off, caster, target, special, new ArrayList<>(),
				area, missiles, lightning, "sound.wav", "loop.wav");
		assertSame(learn, ui.getLearnIconUI());
		assertSame(on.get(0), ui.getOnIconUI(0));
		assertSame(off.get(0), ui.getOffIconUI(0));
		assertSame(caster.get(0), ui.getCasterArt(0));
		assertSame(target.get(0), ui.getTargetArt(0));
		assertSame(special.get(0), ui.getSpecialArt(0));
		assertSame(area.get(0), ui.getAreaEffectArt(0));
		assertSame(missiles.get(0), ui.getMissileArt(0));
		assertSame(caster, ui.getCasterArt());
		assertSame(target, ui.getTargetArt());
		assertSame(special, ui.getSpecialArt());
		assertSame(area, ui.getAreaEffectArt());
		assertSame(missiles, ui.getMissileArt());
		assertSame(lightning, ui.getLightningEffects());
		assertEquals("sound.wav", ui.getEffectSound());
		assertEquals("loop.wav", ui.getEffectSoundLooped());
		assertEquals("origin", ui.getCasterArt(0).getAttachmentPoint().get(0));
		assertEquals(0.25f, ui.getMissileArt(0).getArc(), 0.0001f);
	}

	@Test
	public void tryGetFallsBackToLastElementForLargeIndex() {
		final List<EffectAttachmentUI> effects = new ArrayList<>();
		effects.add(effect("first.mdx"));
		effects.add(effect("last.mdx"));
		final AbilityUI ui = new AbilityUI(null, new ArrayList<>(), new ArrayList<>(), effects,
				new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
				new ArrayList<>(), new ArrayList<>(), null, null);
		assertEquals("first.mdx", ui.getCasterArt(0).getModelPath());
		assertEquals("last.mdx", ui.getCasterArt(1).getModelPath());
		assertEquals("last.mdx", ui.getCasterArt(99).getModelPath());
		assertNull(ui.getOnIconUI(0));
		assertNull(ui.getEffectSound());
		assertTrue(ui.getEffectArt().isEmpty());
	}

	@Test
	public void buffUiGettersUseSharedTryGetContract() {
		final IconUI on = icon("buff");
		final List<EffectAttachmentUI> target = new ArrayList<>();
		target.add(effect("bufftarget.mdx"));
		final List<EffectAttachmentUI> missile = new ArrayList<>();
		missile.add(effect("buffmissile.mdx"));
		final String sound = "buff.wav";
		final String loop = "buffloop.wav";
		final BuffUI ui = new BuffUI(on, target, new ArrayList<>(), new ArrayList<>(), missile,
				sound, loop);
		assertSame(on, ui.getOnIconUI());
		assertEquals("bufftarget.mdx", ui.getTargetArt(0).getModelPath());
		assertEquals("bufftarget.mdx", ui.getTargetArt(5).getModelPath());
		assertEquals("buffmissile.mdx", ui.getMissileArt(0).getModelPath());
		assertNull(ui.getSpecialArt(0));
		assertEquals("buff.wav", ui.getEffectSound());
		assertEquals("buffloop.wav", ui.getEffectSoundLooped());
		assertSame(target, ui.getTargetArt());
		assertSame(missile, ui.getMissileArt());
		assertEquals("learn", icon("learn").getToolTip());
	}
}
