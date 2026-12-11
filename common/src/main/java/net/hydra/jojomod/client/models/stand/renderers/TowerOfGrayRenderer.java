

package net.hydra.jojomod.client.models.stand.renderers;

import net.hydra.jojomod.Roundabout;
import net.hydra.jojomod.client.models.layers.ModEntityRendererClient;
import net.hydra.jojomod.client.models.stand.TowerOfGrayModel;
import net.hydra.jojomod.entity.stand.TowerOfGrayEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class TowerOfGrayRenderer extends StandRenderer<TowerOfGrayEntity> {

    private static final ResourceLocation ANIME_TEXTURE =
            new ResourceLocation(
                    Roundabout.MOD_ID,
                    "textures/stand/tower_of_gray/tower_of_gray.png"
            );

    private static final ResourceLocation MANGA_TEXTURE =
            new ResourceLocation(
                    Roundabout.MOD_ID,
                    "textures/stand/tower_of_gray/tower_of_gray_manga.png"
            );

    private static final ResourceLocation GOLDEN_SCARAB_TEXTURE =
            new ResourceLocation(
                    Roundabout.MOD_ID,
                    "textures/stand/tower_of_gray/tower_of_gray_golden_scarab.png"
            );

    private static final ResourceLocation COCKROACH_TEXTURE =
            new ResourceLocation(
                    Roundabout.MOD_ID,
                    "textures/stand/tower_of_gray/tower_of_gray_cockroach.png"
            );

    private static final ResourceLocation GREEN_TEXTURE =
            new ResourceLocation(
                    Roundabout.MOD_ID,
                    "textures/stand/tower_of_gray/tower_of_gray_green.png"
            );

    private static final ResourceLocation FAMICOM_TEXTURE =
            new ResourceLocation(
                    Roundabout.MOD_ID,
                    "textures/stand/tower_of_gray/tower_of_gray_famicom.png"
            );

    public TowerOfGrayRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new TowerOfGrayModel<>(
                        context.bakeLayer(ModEntityRendererClient.TOWER_OF_GRAY_LAYER)
                ),
                0f
        );
    }

    @Override
    public ResourceLocation getTextureLocation(TowerOfGrayEntity entity) {

        if (entity.getSkin() == TowerOfGrayEntity.SKIN_COCKROACH) {
            return COCKROACH_TEXTURE;
        }

        if (entity.getSkin() == TowerOfGrayEntity.SKIN_GREEN) {
            return GREEN_TEXTURE;
        }

        if (entity.getSkin() == TowerOfGrayEntity.SKIN_FAMICOM) {
            return FAMICOM_TEXTURE;
        }

        if (entity.getSkin() == TowerOfGrayEntity.SKIN_GOLDEN_SCARAB) {
            return GOLDEN_SCARAB_TEXTURE;
        }

        if (entity.getSkin() == TowerOfGrayEntity.SKIN_MANGA) {
            return MANGA_TEXTURE;
        }

        return ANIME_TEXTURE;
    }
}
