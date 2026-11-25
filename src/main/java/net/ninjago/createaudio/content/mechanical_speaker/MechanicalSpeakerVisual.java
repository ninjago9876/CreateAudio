package net.ninjago.createaudio.content.mechanical_speaker;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.ninjago.createaudio.registry.CAPartialModels;

import java.util.function.Consumer;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public class MechanicalSpeakerVisual extends KineticBlockEntityVisual<MechanicalSpeakerBlockEntity> implements SimpleDynamicVisual {
    protected final RotatingInstance cog;
    protected final OrientedInstance membrane;
    final Direction direction;

    public MechanicalSpeakerVisual(VisualizationContext context, MechanicalSpeakerBlockEntity blockEntity, float partialTick) {
        super(context, blockEntity, partialTick);

        direction = blockState.getValue(FACING);

        cog = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFTLESS_COGWHEEL))
                .createInstance();
        membrane = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(CAPartialModels.SPEAKER_MEMBRANE))
                .createInstance();

        cog.setup(blockEntity)
           .setPosition(getVisualPosition())
           .rotateToFace(Direction.UP, direction)
           .setChanged();

        membrane.position(getVisualPosition())
                .rotateTo(Direction.UP, direction)
                .setChanged();
    }

    @Override
    public void update(float pt) {
        cog.setup(blockEntity)
                .setChanged();
        updatePosition(0);
    }

    @Override
    public void beginFrame(Context ctx) {
        updatePosition(ctx.partialTick());
    }

    private void updatePosition(float partialTick) {
        Vec3i facingVec = direction.getNormal();
        BlockPos blockPos = getVisualPosition();

        float distance = (float) Math.sin((partialTick + blockEntity.clientTicks) * 2.) * 0.02f;

        float x = blockPos.getX() + ((float) facingVec.getX()) * distance;
        float y = blockPos.getY() + ((float) facingVec.getY()) * distance;
        float z = blockPos.getZ() + ((float) facingVec.getZ()) * distance;

        membrane.position(x, y, z).setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(pos, cog);
        relight(pos, membrane);
    }

    @Override
    protected void _delete() {
        cog.delete();
        membrane.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(cog);
        consumer.accept(membrane);
    }
}
