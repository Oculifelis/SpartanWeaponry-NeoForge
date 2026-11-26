package org.xiyu.spartanweaponryunofficial.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.client.renderer.entity.ModelLayers;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Draws quivers worn in the Curios back slot. Only loaded when Curios is installed.
 */
public final class CurioRenderer {
    private CurioRenderer() {}

    public static void register() {
        register(ModItems.SMALL_ARROW_QUIVER, ModelLayers.SMALL_ARROW_QUIVER, SmallArrowQuiverModel::new, "quiver_arrow_small");
        register(ModItems.MEDIUM_ARROW_QUIVER, ModelLayers.MEDIUM_ARROW_QUIVER, MediumArrowQuiverModel::new, "quiver_arrow_medium");
        register(ModItems.LARGE_ARROW_QUIVER, ModelLayers.LARGE_ARROW_QUIVER, LargeArrowQuiverModel::new, "quiver_arrow_large");
        register(ModItems.HUGE_ARROW_QUIVER, ModelLayers.LARGE_ARROW_QUIVER, LargeArrowQuiverModel::new, "quiver_arrow_huge");

        register(ModItems.SMALL_BOLT_QUIVER, ModelLayers.SMALL_BOLT_QUIVER, SmallBoltQuiverModel::new, "quiver_bolt_small");
        register(ModItems.MEDIUM_BOLT_QUIVER, ModelLayers.MEDIUM_BOLT_QUIVER, MediumBoltQuiverModel::new, "quiver_bolt_medium");
        register(ModItems.LARGE_BOLT_QUIVER, ModelLayers.LARGE_BOLT_QUIVER, LargeBoltQuiverModel::new, "quiver_bolt_large");
        register(ModItems.HUGE_BOLT_QUIVER, ModelLayers.LARGE_BOLT_QUIVER, LargeBoltQuiverModel::new, "quiver_bolt_huge");
    }

    private static void register(Supplier<? extends Item> item, ModelLayerLocation layer, Function<ModelPart, ? extends QuiverModelBase> factory, String texture) {
        Renderer renderer = new Renderer(layer, factory,
                Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, "textures/model/" + texture + ".png"));
        ICurioRenderer.register(item.get(), () -> renderer);
    }

    public static final class Renderer implements ICurioRenderer {
        private final ModelLayerLocation layer;
        private final Function<ModelPart, ? extends QuiverModelBase> factory;
        private final Identifier texture;
        private QuiverModelBase model;
        private EntityModelSet bakedFrom;

        Renderer(ModelLayerLocation layer, Function<ModelPart, ? extends QuiverModelBase> factory, Identifier texture) {
            this.layer = layer;
            this.factory = factory;
            this.texture = texture;
        }

        private QuiverModelBase getModel(EntityRendererProvider.Context context) {
            // Rebake when resources reload and the game hands out a new model set.
            EntityModelSet modelSet = context.getModelSet();
            if (this.model == null || this.bakedFrom != modelSet) {
                this.model = this.factory.apply(context.bakeLayer(this.layer));
                this.bakedFrom = modelSet;
            }
            return this.model;
        }

        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack poseStack,
                SubmitNodeCollector collector,
                int light,
                S renderState,
                RenderLayerParent<S, M> renderLayerParent,
                EntityRendererProvider.Context context,
                float yRotation,
                float xRotation) {
            QuiverModelBase quiverModel = this.getModel(context);
            int arrows = stack.getItem() instanceof QuiverBaseItem quiver ? quiver.getAmmoCount(stack) : 0;

            poseStack.pushPose();
            // Follow the wearer's body so the quiver leans and drops when crouching.
            if (renderLayerParent.getModel() instanceof HumanoidModel<?> humanoid)
                humanoid.body.translateAndRotate(poseStack);
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(this.texture), (pose, buffer) -> {
                PoseStack local = new PoseStack();
                local.last().set(pose);
                quiverModel.renderQuiver(arrows, local, buffer, light, OverlayTexture.NO_OVERLAY, -1);
            });
            poseStack.popPose();
        }
    }
}
