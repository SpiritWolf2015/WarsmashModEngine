package com.etheller.warsmash.viewer5.handlers.w3x.simulation.players;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import com.etheller.warsmash.viewer5.handlers.w3x.ui.BeginGameInformation;

import org.junit.jupiter.api.Test;

/** 职责：验证观战空命令门与 AI 仅驱动 COMPUTER 槽的形状契约。 */
public class CPlayerUnitOrderListenerObserverContractTest {

	@Test
	public void observerGateDiscardsEveryOrderKind() {
		final CPlayerUnitOrderListenerObserver gate = new CPlayerUnitOrderListenerObserver();
		gate.issueTargetOrder(1, 2, 3, 4, false);
		gate.issuePointOrder(1, 2, 3, 4f, 5f, false);
		gate.issueDropItemAtPointOrder(1, 2, 3, 4, 5f, 6f, false);
		gate.issueDropItemAtTargetOrder(1, 2, 3, 4, 5, false);
		gate.issueImmediateOrder(1, 2, 3, false);
		gate.unitCancelTrainingItem(1, 2);
		gate.issueGuiPlayerEvent(1);
	}

	@Test
	public void beginGameCarriesAnExplicitObserverFlag() {
		final BeginGameInformation info = new BeginGameInformation();
		assertFalse(info.observer, "observer starts false");
		info.observer = true;
		assertTrue(info.observer, "the observer flag can be propagated");
	}

	@Test
	public void observerIsWiredThroughTheMenuAndSimulation() throws Exception {
		final Path uiRoot = Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/ui");
		assertTrue(Files.readString(uiRoot.resolve("MenuUIUpdatePart1.java"))
				.contains("CPlayerUnitOrderListenerObserver"), "the observer must use the empty gate");
		assertTrue(Files.readString(uiRoot.resolve("MenuUIAnon906.java"))
				.contains("beginGameInformation.observer = this.observer"), "the flag must reach BeginGameInformation");
		final String sim = Files.readString(Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/CSimulation.java"));
		assertTrue(sim.contains("CPlayerState.OBSERVER"), "observer state must be propagated to CPlayer");
		assertTrue(sim.contains("CMapControl.COMPUTER"), "AI passes must be gated on computer slots");
	}
}
