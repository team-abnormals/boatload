package com.teamabnormals.boatload.core.api;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;

public interface VehicleCushionModel {
	CubeDeformation SMALL_INFLATE = new CubeDeformation(0.001F);

	ModelPart boatload$cushion();

	void boatload$setVisible(boolean visible);

	void boatload$setPaddleVisibility(boolean visible);

	String boatload$getMaterialName();

	default boolean boatload$shouldRenderAsOverlay() {
		return true;
	}
}
