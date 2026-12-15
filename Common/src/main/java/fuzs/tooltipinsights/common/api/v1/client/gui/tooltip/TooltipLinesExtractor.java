package fuzs.tooltipinsights.common.api.v1.client.gui.tooltip;

import fuzs.puzzleslib.common.api.client.gui.v2.tooltip.ClientComponentSplitter;
import fuzs.puzzleslib.common.api.util.v1.ComponentHelper;
import fuzs.tooltipinsights.common.api.v1.config.TooltipComponentsConfig;
import fuzs.tooltipinsights.common.impl.network.chat.contents.objects.WidthLimitedSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.apache.commons.lang3.mutable.MutableBoolean;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public abstract class TooltipLinesExtractor<T, C extends TooltipComponentsConfig> {
    private final boolean supportsDecorations;

    public TooltipLinesExtractor(boolean supportsDecorations) {
        this.supportsDecorations = supportsDecorations;
    }

    public static <T, C extends TooltipComponentsConfig> List<Component> getTooltipLines(List<TooltipLinesExtractor<T, C>> extractorList, Component decorationComponent, Style style, T value, C tooltipComponents) {
        Font font = Minecraft.getInstance().font;
        Component indentComponent = Component.object(new WidthLimitedSprite(font.width(decorationComponent)));
        MutableBoolean isMissingDecoration = new MutableBoolean(true);
        List<Component> tooltipLines = new ArrayList<>();

        for (TooltipLinesExtractor<T, C> extractor : extractorList) {
            int maxWidth = extractor.getMaxWidth(decorationComponent, font);
            List<Component> list = extractor.getTooltipLines(tooltipComponents, value, maxWidth).toList();

            if (extractor.supportsDecorations) {
                for (Component tooltipLine : list) {
                    List<Component> lines = font.width(tooltipLine) > maxWidth ?
                            ClientComponentSplitter.splitTooltipLines(maxWidth, tooltipLine)
                                    .map(ComponentHelper::getAsComponent)
                                    .toList() : List.of(tooltipLine);
                    for (Component line : lines) {
                        Component component;

                        if (isMissingDecoration.isTrue()) {
                            isMissingDecoration.setFalse();
                            component = decorationComponent;
                        } else {
                            component = indentComponent;
                        }

                        tooltipLines.add(Component.empty().append(component).append(line).withStyle(style));
                    }
                }
            } else {
                tooltipLines.addAll(list);
            }
        }

        return tooltipLines;
    }

    private int getMaxWidth(Component component, Font font) {
        return this.supportsDecorations ? Math.max(1, Tooltip.MAX_WIDTH - font.width(component)) : Tooltip.MAX_WIDTH;
    }

    protected abstract boolean isEnabled(C tooltipComponents);

    public abstract Stream<Component> getTooltipLines(T value, int maxWidth);

    public final Stream<Component> getTooltipLines(C tooltipComponents, T value, int maxWidth) {
        if (this.isEnabled(tooltipComponents)) {
            return this.getTooltipLines(value, maxWidth);
        } else {
            return Stream.empty();
        }
    }

    public <E extends TooltipLinesExtractor<?, ?>> E cast() {
        return (E) this;
    }
}
