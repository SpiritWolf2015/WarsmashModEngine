package com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.warsmash.parsers.fdf.datamodel.FrameTemplateEnvironment;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;

import org.junit.jupiter.api.Test;

/** 职责：验证命令卡预览接收器的需求文本累积、禁用标记与冷却/魔法字段。 */
public class CommandCardPreviewCallbackContractTest {

	private static CommandCardActivationReceiverPreviewCallback callback() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		templates.addDecoratedString("REQUIRESTOOLTIP", "Requires");
		templates.addDecoratedString("INFOPANEL_LEVEL", "Level %u");
		return new CommandCardActivationReceiverPreviewCallback().setup(null, null, templates).reset();
	}

	@Test
	public void setupAndResetClearEveryObservableFlag() {
		final CommandCardActivationReceiverPreviewCallback callback = callback();
		assertSame(callback, callback.reset());
		assertFalse(callback.isShowingRequirements());
		assertEquals("", callback.getRequirementsText());
		assertFalse(callback.isDisabled());
		assertFalse(callback.isOmitIconEntirely());
		assertFalse(callback.isNotEnoughMana());
		assertEquals(0f, callback.getCooldownRemaining(), 0.0001f);
		assertEquals(0f, callback.getCooldownMax(), 0.0001f);
	}

	@Test
	public void emptyCallbacksLeaveStateUntouched() {
		final CommandCardActivationReceiverPreviewCallback callback = callback();
		callback.useOk();
		callback.unknownReasonUseNotOk();
		callback.notAnActiveAbility();
		callback.noChargesRemaining();
		assertFalse(callback.isShowingRequirements());
		assertFalse(callback.isDisabled());
		assertFalse(callback.isOmitIconEntirely());
	}

	@Test
	public void requirementTextAccumulatesWithHeaderOnlyOnce() {
		final CommandCardActivationReceiverPreviewCallback callback = callback();
		callback.missingRequirement("Footman");
		assertTrue(callback.isDisabled());
		assertTrue(callback.isShowingRequirements());
		assertEquals("Requires|n - Footman|n", callback.getRequirementsText());
		callback.missingRequirement("2 Archers");
		assertEquals("Requires|n - Footman|n - 2 Archers|n", callback.getRequirementsText());
		callback.reset();
		assertFalse(callback.isShowingRequirements());
		assertFalse(callback.isDisabled());
	}

	@Test
	public void heroLevelRequirementIsFormattedThroughTheTemplate() {
		final CommandCardActivationReceiverPreviewCallback callback = callback();
		callback.missingHeroLevelRequirement(3);
		assertEquals("Requires|n - Level 3|n", callback.getRequirementsText());
		assertTrue(callback.isDisabled());
	}

	@Test
	public void failureFlagsAndCooldownFieldsAreIndependent() {
		final CommandCardActivationReceiverPreviewCallback callback = callback();
		callback.noHeroSkillPointsAvailable();
		assertTrue(callback.isDisabled());
		callback.techtreeMaximumReached();
		assertTrue(callback.isOmitIconEntirely());
		callback.techItemAlreadyInProgress();
		callback.disabled();
		callback.activationCheckFailed("Nogold");
		assertFalse(callback.isNotEnoughMana());
		callback.activationCheckFailed(CommandStringErrorKeys.NOT_ENOUGH_MANA);
		assertTrue(callback.isNotEnoughMana());
		callback.cooldownNotYetReady(2f, 5f);
		assertEquals(2f, callback.getCooldownRemaining(), 0.0001f);
		assertEquals(5f, callback.getCooldownMax(), 0.0001f);
		callback.reset();
		assertFalse(callback.isDisabled());
		assertFalse(callback.isOmitIconEntirely());
		assertEquals(0f, callback.getCooldownRemaining(), 0.0001f);
	}

	@Test
	public void rawcodeRequirementNeedsConfiguredDataContainers() {
		final CommandCardActivationReceiverPreviewCallback callback = callback();
		try {
			callback.missingRequirement(War3ID.fromString("hfoo"), 1);
			fail("Expected a null data container to be rejected");
		}
		catch (final NullPointerException exception) {
			assertFalse(callback.isShowingRequirements());
		}
	}
}
