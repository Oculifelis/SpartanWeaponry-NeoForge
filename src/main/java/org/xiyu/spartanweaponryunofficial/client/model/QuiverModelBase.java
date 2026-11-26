package org.xiyu.spartanweaponryunofficial.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import java.util.List;

public abstract class QuiverModelBase extends Model<EntityRenderState> {
    protected int arrowsToRender = 0;
    private final List<ModelPart> bodyParts;

    public QuiverModelBase(ModelPart rootModel) {
        super(rootModel, RenderTypes::entityCutout);
        this.bodyParts = List.of(rootModel.getChild("quiver"), rootModel.getChild("strap_front"),
                rootModel.getChild("strap_top"), rootModel.getChild("strap_back"), rootModel.getChild("strap_bottom"));
    }

    public void setArrowsToRender(int arrowsToRender) {
        this.arrowsToRender = arrowsToRender;
    }

    /**
     * Renders the quiver body and straps, then as many arrows or bolts as the given ammo count allows.
     */
    public void renderQuiver(int arrows, PoseStack mStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        for (ModelPart part : this.bodyParts)
            part.render(mStack, buffer, packedLight, packedOverlay, color);
        this.renderArrows(arrows, mStack, buffer, packedLight, packedOverlay, color);
    }

    protected abstract void renderArrows(int arrows, PoseStack mStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color);
}
