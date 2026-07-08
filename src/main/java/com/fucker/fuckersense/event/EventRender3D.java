package com.fucker.fuckersense.event;

import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class EventRender3D extends Event {
    private final MatrixStack matrices;
    private final Camera camera;
    private final float tickDelta;
    private final Matrix4f positionMatrix;
    private final Matrix4f projectionMatrix;

    public EventRender3D(MatrixStack matrices, Camera camera, float tickDelta, Matrix4f positionMatrix, Matrix4f projectionMatrix) {
        this.matrices = matrices;
        this.camera = camera;
        this.tickDelta = tickDelta;
        this.positionMatrix = positionMatrix;
        this.projectionMatrix = projectionMatrix;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }

    public Camera getCamera() {
        return camera;
    }

    public float getTickDelta() {
        return tickDelta;
    }

    public Matrix4f getPositionMatrix() {
        return positionMatrix;
    }

    public Matrix4f getProjectionMatrix() {
        return projectionMatrix;
    }
}