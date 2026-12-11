package dev.vitrail.render;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import org.joml.Vector4fc;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

/**
 * Builds the descriptor a render pass is opened from. Minecraft 26.2 fills a descriptor in place
 * and 26.3 builds a record out of a builder; the attachments, their clears and the area are the
 * same on both, and this class is the one spelling the engine writes against.
 * <p>
 * <strong>The 26.4 half.</strong> A descriptor on this game is built <em>against a layout</em>
 * ({@code RenderPassLayout}), which names the format of every attachment before any image is
 * attached, and the builder then takes one view per format in order. The formats here are read off
 * the views as they are attached, and the layout is built from that list at {@link #build}: a
 * shared build hands this class the same attachments it handed the older two games, and the
 * difference stays inside.
 * <p>
 * A colour slot no image stands behind still occupies its index in the pipeline's target states on
 * this game, so the layout holds one for it and the pass attaches a placeholder image of the same
 * size, neither loaded nor stored; the pipeline's null state at that index is what keeps every
 * write off it, so nothing ever reads what the placeholder holds.
 */
public final class PassDescriptor {

        /** The one format a placeholder stands in for, whichever the slot's own formats were. */
        private static final GpuFormat PLACEHOLDER_FORMAT = GpuFormat.RGBA8_UNORM;

        /**
         * The placeholder image standing behind an unused slot, one at a time: the last size asked
         * for. A pass of the engine holds its slots against one size, so one serves every unused
         * slot of every descriptor until the size changes, and the change only happens between
         * frames.
         */
        private static GpuTextureView placeholder;
        private static int placeholderWidth;
        private static int placeholderHeight;

        private final Supplier<String> label;
        private final List<Slot> slots = new ArrayList<>();
        private RenderPass.@Nullable RenderArea area;

        /** One attachment slot: the image standing behind it, or null where none does. */
        private record Slot(GpuFormat format, @Nullable GpuTextureView view,
                        RenderPassDescriptor.Attachment.@Nullable ClearValue clear, boolean depth) {
        }

        private PassDescriptor(Supplier<String> label) {
                this.label = label;
        }

        /** Starts a descriptor for a pass labelled as {@code label} says. */
        public static PassDescriptor create(Supplier<String> label) {
                return new PassDescriptor(label);
        }

        /** Attaches a colour image, loaded as it stands. */
        public PassDescriptor withColorAttachment(GpuTextureView view) {
                return attach(view.texture().getFormat(), view, null, false);
        }

        /** Attaches a colour image, emptied to {@code clear} where one is given. */
        public PassDescriptor withColorAttachment(GpuTextureView view, Optional<Vector4fc> clear) {
                return attach(view.texture().getFormat(), view,
                                clear.isPresent() ? colourClear(clear.get()) : null, false);
        }

        /** Holds a colour slot no image stands behind, so the next one keeps its index. */
        public PassDescriptor withUnusedColorAttachment() {
                this.slots.add(new Slot(PLACEHOLDER_FORMAT, null, null, false));
                return this;
        }

        /** Attaches a depth image, loaded as it stands. */
        public PassDescriptor withDepthAttachment(GpuTextureView view) {
                return attach(view.texture().getFormat(), view, null, true);
        }

        /** Attaches a depth image, emptied to {@code clear} where one is given. */
        public PassDescriptor withDepthAttachment(GpuTextureView view, OptionalDouble clear) {
                return attach(view.texture().getFormat(), view,
                                clear.isPresent() ? depthClear(clear.getAsDouble()) : null, true);
        }

        /** Restricts the pass to one area of its attachments. */
        public PassDescriptor withRenderArea(RenderPass.RenderArea area) {
                this.area = area;
                return this;
        }

        private PassDescriptor attach(GpuFormat format, GpuTextureView view,
                        RenderPassDescriptor.Attachment.@Nullable ClearValue clear, boolean depth) {
                this.slots.add(new Slot(format, view, clear, depth));
                return this;
        }

        /** The descriptor as the game's encoder takes it. */
        public RenderPassDescriptor build() {
                GpuTextureView first = firstImage();
                RenderPassLayout layout = RenderPassLayout.simple(String.valueOf(this.label.get()),
                                formats()[0], tail(formats()));

                RenderPassDescriptor.Builder builder = RenderPassDescriptor.builder(this.label, layout);
                for (Slot slot : this.slots) {
                        // An unused slot's placeholder is neither loaded nor stored: nothing of it is
                        // read and nothing is written, so it is a slot that holds its place and no more.
                        RenderPassDescriptor.Attachment attached = slot.view() != null
                                        ? new RenderPassDescriptor.Attachment(slot.view(), true, true, slot.clear())
                                        : new RenderPassDescriptor.Attachment(
                                                        placeholder(first.getWidth(0), first.getHeight(0)), false, false, null);
                        builder.withAttachment(attached);
                }

                return this.area != null ? builder.build(this.area) : builder.build();
        }

        /** The first image standing behind any slot, which sizes the placeholder. */
        private GpuTextureView firstImage() {
                for (Slot slot : this.slots) {
                        if (slot.view() != null) {
                                return slot.view();
                        }
                }

                throw new IllegalStateException("A descriptor of only unused slots cannot be built");
        }

        private GpuFormat[] formats() {
                return this.slots.stream().map(Slot::format).toArray(GpuFormat[]::new);
        }

        private static GpuFormat[] tail(GpuFormat[] formats) {
                GpuFormat[] rest = new GpuFormat[formats.length - 1];
                System.arraycopy(formats, 1, rest, 0, rest.length);
                return rest;
        }

        /**
         * The placeholder image of one size, made where it is not held already. The pass neither
         * loads nor stores it, so what it holds is never read, and it is only ever replaced at a
         * size change, which happens between frames.
         */
        private static GpuTextureView placeholder(int width, int height) {
                if (placeholder == null || placeholderWidth != width || placeholderHeight != height) {
                        if (placeholder != null) {
                                placeholder.close();
                        }

                        placeholder = new com.mojang.blaze3d.pipeline.TextureTarget("Vitrail unused slot",
                                        width, height, PLACEHOLDER_FORMAT, null).getColorTextureView();
                        placeholderWidth = width;
                        placeholderHeight = height;
                }

                return placeholder;
        }

        private static RenderPassDescriptor.Attachment.ClearValue colourClear(Vector4fc clear) {
                return new RenderPassDescriptor.Attachment.ClearValue(clear, 0.0F, (byte) 0);
        }

        private static RenderPassDescriptor.Attachment.ClearValue depthClear(double clear) {
                return new RenderPassDescriptor.Attachment.ClearValue(new org.joml.Vector4f(),
                                (float) clear, (byte) 0);
        }
}
