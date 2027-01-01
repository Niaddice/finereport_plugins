import type { ValueTypeMode } from '../types';

export interface ControlMetricsInput {
  width: number;
  height: number;
  fontSize?: number;
  isSingleMode: boolean;
  isDateTime: boolean;
  hasLabel: boolean;
  borderWidth?: number;
  borderRadius?: number;
}

export interface ControlMetrics {
  fontSize: number;
  sepFontSize: number;
  iconSize: number;
  padX: number;
  sepPadX: number;
  gap: number;
  borderWidth: number;
  borderRadius: number;
  heightScale: number;
}

export interface PopupResponsiveInput {
  viewportWidth: number;
  viewportHeight: number;
  hostScale: number;
  hostHeight: number;
  enablePresets: boolean;
  isSingleMode: boolean;
  valueType: ValueTypeMode;
  presetWidth: number;
  naturalWidth?: number;
  naturalHeight?: number;
}

export interface PopupResponsivePlan {
  stackedPresets: boolean;
  stackPanels: boolean;
  scale: number;
  maxWidth: number;
  maxHeight: number;
}

export interface RectLike {
  left: number;
  top: number;
  right: number;
  bottom: number;
  width: number;
  height: number;
}

function clamp(val: number, min: number, max: number): number {
  return Math.max(min, Math.min(max, val));
}

// Chrome 75 lacks CSS clamp(). Keep fixed px independent of viewport bounds.
export function resolveFontSize(
  size: string,
  viewport: { width: number; height: number },
  min: number,
  max: number,
  emBase?: number
): number | undefined {
  if (emBase !== undefined) {
    const relative = /^(\d*\.?\d+)(?:em)?$/i.exec(size.trim());
    if (relative) {
      const px = Number(relative[1]) * emBase;
      return px > 0 && Number.isFinite(px) ? px : undefined;
    }
  }
  const match = /^(\d*\.?\d+)(px|vw|vh)$/i.exec(size.trim());
  if (!match) return undefined;
  const value = Number(match[1]);
  if (!Number.isFinite(value) || value <= 0) return undefined;
  const unit = match[2].toLowerCase();
  if (unit === 'px') return value;
  const dimension = unit === 'vw' ? viewport.width : viewport.height;
  if (dimension <= 0) return undefined;
  return clamp(value * dimension / 100, min, max);
}

/**
 * Computes adaptive typography, icon, and padding metrics for the date control
 * based on its actual rendered container size across compact, standard, and 4K/big-screen layouts.
 */
export function computeControlMetrics(input: ControlMetricsInput): ControlMetrics {
  const w = Number.isFinite(input.width) ? input.width : 0;
  const h = Number.isFinite(input.height) ? input.height : 0;

  let fontSize = 14;
  let padX = 11;
  let sepPadX = 8;
  let gap = 8;

  if (h > 0 && h < 28) {
    fontSize = clamp(Math.round(h * 0.46), 11, 13);
    padX = clamp(Math.round(h * 0.30), 6, 10);
    sepPadX = clamp(Math.round(h * 0.22), 4, 7);
    gap = clamp(Math.round(h * 0.22), 4, 7);
  } else if (h > 38) {
    fontSize = clamp(Math.round(h * 0.40), 15, 24);
    padX = clamp(Math.round(h * 0.30), 12, 18);
    sepPadX = clamp(Math.round(h * 0.20), 8, 12);
    gap = clamp(Math.round(h * 0.20), 8, 12);
  }

  // Tighten horizontal density when the control width is narrow relative to its content
  if (w > 0) {
    if (input.isSingleMode) {
      const tightThreshold = input.isDateTime ? 200 : 140;
      const ultraTightThreshold = input.isDateTime ? 165 : 115;
      if (w < tightThreshold) {
        padX = Math.min(padX, 6);
        gap = Math.min(gap, 4);
        fontSize = Math.min(fontSize, 12);
      }
      if (w < ultraTightThreshold) {
        padX = Math.min(padX, 4);
        fontSize = Math.min(fontSize, 11);
      }
    } else {
      const labelAllowance = input.hasLabel ? 70 : 0;
      const tightThreshold = (input.isDateTime ? 360 : 250) + labelAllowance;
      const ultraTightThreshold = (input.isDateTime ? 300 : 205) + labelAllowance;
      if (w < tightThreshold) {
        padX = Math.min(padX, 6);
        sepPadX = Math.min(sepPadX, 4);
        gap = Math.min(gap, 4);
        fontSize = Math.min(fontSize, 12);
      }
      if (w < ultraTightThreshold) {
        padX = Math.min(padX, 4);
        sepPadX = Math.min(sepPadX, 2);
        fontSize = Math.min(fontSize, 11);
      }
    }
  }

  // Keep compact layouts, but scale their spacing with the chosen base font.
  const referenceFont = fontSize;
  // A designer-specified size takes precedence over compact and large-screen typography.
  if (typeof input.fontSize === 'number' && Number.isFinite(input.fontSize) && input.fontSize > 0) {
    fontSize = input.fontSize;
  }

  const baseBorderWidth =
    typeof input.borderWidth === 'number' && Number.isFinite(input.borderWidth)
      ? Math.max(0, input.borderWidth)
      : 1;
  const baseBorderRadius =
    typeof input.borderRadius === 'number' && Number.isFinite(input.borderRadius)
      ? Math.max(0, input.borderRadius)
      : 6;

  // Compute proportional height scale relative to 32px standard baseline (keeps 28-36px exact 1:1)
  const heightScale =
    h > 0 && (h < 28 || h > 36) ? clamp(h / 32, 0.72, 1.8) : 1;

  const scaledBorderWidth =
    baseBorderWidth <= 0 ? 0 : Math.max(1, Math.round(baseBorderWidth * heightScale));
  const rawScaledRadius =
    baseBorderRadius <= 0 ? 0 : Math.max(1, Math.round(baseBorderRadius * heightScale));
  const scaledBorderRadius =
    h > 0 ? Math.min(rawScaledRadius, Math.floor(h / 2)) : rawScaledRadius;

  return {
    fontSize,
    sepFontSize: fontSize * 13 / 14,
    iconSize: fontSize,
    padX: padX * fontSize / referenceFont,
    sepPadX: sepPadX * fontSize / referenceFont,
    gap: gap * fontSize / referenceFont,
    borderWidth: scaledBorderWidth,
    borderRadius: scaledBorderRadius,
    heightScale: Math.round(heightScale * 1000) / 1000,
  };
}

/**
 * Estimates and computes the responsive layout & uniform scale for the body-mounted calendar popup.
 * Handles:
 *  - Small / low-res / split-screen viewports (stacks presets on top, stacks panels if ultra-narrow, shrinks to fit)
 *  - High-res / 4K / FRM CSS-transformed big screens (scales popup proportionally while staying inside viewport)
 */
export function computePopupResponsivePlan(input: PopupResponsiveInput): PopupResponsivePlan {
  const vw = Math.max(240, Number.isFinite(input.viewportWidth) ? input.viewportWidth : 1280);
  const vh = Math.max(240, Number.isFinite(input.viewportHeight) ? input.viewportHeight : 720);
  const margin = 16;
  const availW = Math.max(200, vw - margin);
  const availH = Math.max(200, vh - margin);

  const isRange = !input.isSingleMode;
  const isDateTime = input.valueType === 'datetime';
  const isTimeOnly = input.valueType === 'time';
  const hasPresets = isRange && !isTimeOnly && input.enablePresets;
  const presetW = hasPresets ? clamp(input.presetWidth || 112, 80, 200) : 0;

  // Baseline unscaled panel dimensions (Ant Design Vue 4)
  const estCalendarW = isSingleOrTimeWidth(isRange, isTimeOnly, isDateTime);
  const estCalendarH = isTimeOnly ? 270 : isDateTime ? 360 : 316;

  // Stack presets horizontally along the top when side-by-side would crowd or exceed viewport width
  const stackedPresets = hasPresets && estCalendarW + presetW > availW;

  // Stack dual calendar panels vertically only on very narrow viewports (< 600px)
  const stackPanels = isRange && !isTimeOnly && availW < 580;

  // Determine desired scale:
  // 1) Follow ancestor FRM CSS transform scale directly when present (avoid double-scaling).
  // 2) Otherwise continuously adapt relative to 1920px baseline (clamped to 0.85x..1.5x,
  //    mirroring theme-widget's 1920px vw scaling so all popup px settings scale across 1366p/1080p/2K/4K).
  const rawHostScale = Number.isFinite(input.hostScale) && input.hostScale > 0 ? input.hostScale : 1;
  let desiredScale: number;
  if (Math.abs(rawHostScale - 1) > 0.05) {
    desiredScale = clamp(rawHostScale, 0.75, 1.8);
  } else {
    desiredScale = clamp(vw / 1920, 0.85, 1.5);
  }

  // Use actual measured unscaled popup dimensions when available, otherwise estimate
  const effectiveW =
    input.naturalWidth && input.naturalWidth > 0
      ? input.naturalWidth
      : stackPanels
        ? Math.min(estCalendarW, 300)
        : estCalendarW + (stackedPresets ? 0 : presetW);

  const effectiveH =
    input.naturalHeight && input.naturalHeight > 0
      ? input.naturalHeight
      : (stackPanels ? estCalendarH * 2 : estCalendarH) + (stackedPresets ? 44 : 0);

  // Clamp scale so scaled popup never overflows viewport (down to readable 0.72 floor; CSS overflow handles extreme tiny windows)
  const fitScaleW = effectiveW > 0 ? availW / effectiveW : 1;
  const fitScaleH = effectiveH > 0 ? availH / effectiveH : 1;
  const maxFittingScale = Math.min(fitScaleW, fitScaleH);

  let finalScale = desiredScale;
  if (effectiveW * finalScale > availW || effectiveH * finalScale > availH) {
    finalScale = clamp(Math.min(desiredScale, maxFittingScale), 0.72, 1.8);
  }

  // Snap near-1.0 scales to exact 1 only when unscaled dimensions fit cleanly inside viewport
  if (Math.abs(finalScale - 1) < 0.03 && effectiveW <= availW && effectiveH <= availH) {
    finalScale = 1;
  } else {
    finalScale = Math.round(finalScale * 1000) / 1000;
  }

  return {
    stackedPresets,
    stackPanels,
    scale: finalScale,
    maxWidth: Math.floor(availW / finalScale),
    maxHeight: Math.floor(availH / finalScale),
  };
}

function isSingleOrTimeWidth(isRange: boolean, isTimeOnly: boolean, isDateTime: boolean): number {
  if (isTimeOnly) {
    return isRange ? 360 : 200;
  }
  if (!isRange) {
    return isDateTime ? 450 : 288;
  }
  return isDateTime ? 730 : 568;
}

/**
 * Computes the pixel delta (dx, dy) needed to keep a rendered popup rect strictly within
 * the visible viewport with a safe edge margin, flipping vertically above the trigger when helpful.
 */
export function computeViewportClampDelta(
  popupRect: RectLike,
  triggerRect: RectLike | null,
  viewportWidth: number,
  viewportHeight: number,
  margin = 8
): { dx: number; dy: number } {
  let dx = 0;
  let dy = 0;

  if (popupRect.right > viewportWidth - margin) {
    dx = viewportWidth - margin - popupRect.right;
  }
  if (popupRect.left + dx < margin) {
    dx = margin - popupRect.left;
  }

  if (popupRect.bottom > viewportHeight - margin) {
    // Prefer flipping cleanly above the trigger if there is room above
    if (triggerRect && triggerRect.top - popupRect.height - 4 >= margin) {
      dy = triggerRect.top - 4 - popupRect.height - popupRect.top;
    } else {
      dy = viewportHeight - margin - popupRect.bottom;
    }
  }
  if (popupRect.top + dy < margin) {
    dy = margin - popupRect.top;
  }

  return {
    dx: Math.round(dx),
    dy: Math.round(dy),
  };
}

/**
 * Detects the effective CSS transform scale applied by FineReport ancestor containers
 * (e.g. FRM big-screen transform: scale(...)) by comparing visual bounding rect to layout offset size.
 */
export function detectElementScale(el: HTMLElement | null): number {
  if (!el) return 1;
  const layoutW = el.offsetWidth;
  const layoutH = el.offsetHeight;
  if (layoutW <= 0 && layoutH <= 0) return 1;
  const rect = el.getBoundingClientRect();
  const sx = layoutW > 0 ? rect.width / layoutW : 1;
  const sy = layoutH > 0 ? rect.height / layoutH : 1;
  const avg = layoutW > 0 && layoutH > 0 ? (sx + sy) / 2 : layoutW > 0 ? sx : sy;
  if (!Number.isFinite(avg) || avg <= 0.1 || avg > 10) {
    return 1;
  }
  return Math.abs(avg - 1) < 0.03 ? 1 : Math.round(avg * 1000) / 1000;
}
