import { describe, expect, it } from 'vitest';
import {
  computeControlMetrics,
  computePopupResponsivePlan,
  computeViewportClampDelta,
} from '../src/utils/responsive';

describe('responsive utils - control adaptive metrics across resolutions', () => {
  it('preserves standard Ant Design metrics at default 320x32 size', () => {
    const m = computeControlMetrics({
      width: 320,
      height: 32,
      isSingleMode: false,
      isDateTime: false,
      hasLabel: false,
    });
    expect(m).toEqual({
      fontSize: 14,
      sepFontSize: 13,
      iconSize: 14,
      padX: 11,
      sepPadX: 8,
      gap: 8,
      borderWidth: 1,
      borderRadius: 6,
      heightScale: 1,
    });
  });

  it('tightens typography, padding, and scales borderRadius/borderWidth for compact heights (22px-25px)', () => {
    const m25 = computeControlMetrics({
      width: 240,
      height: 25,
      isSingleMode: false,
      isDateTime: false,
      hasLabel: false,
      borderWidth: 1,
      borderRadius: 10,
    });
    expect(m25.fontSize).toBeLessThanOrEqual(12);
    expect(m25.padX).toBeLessThanOrEqual(7);
    expect(m25.sepPadX).toBeLessThanOrEqual(5);
    expect(m25.borderWidth).toBe(1);
    expect(m25.borderRadius).toBe(8);

    const mUltraNarrow = computeControlMetrics({
      width: 190,
      height: 24,
      isSingleMode: false,
      isDateTime: false,
      hasLabel: false,
    });
    expect(mUltraNarrow.fontSize).toBe(11);
    expect(mUltraNarrow.padX).toBe(4);
    expect(mUltraNarrow.sepPadX).toBe(2);
  });

  it('scales typography, icons, padding, borderWidth, and borderRadius up on 4K / large-height containers (48px-64px)', () => {
    const m4k = computeControlMetrics({
      width: 520,
      height: 52,
      isSingleMode: false,
      isDateTime: false,
      hasLabel: true,
      borderWidth: 1,
      borderRadius: 6,
    });
    expect(m4k.fontSize).toBeGreaterThanOrEqual(20);
    expect(m4k.fontSize).toBeLessThanOrEqual(24);
    expect(m4k.iconSize).toBeGreaterThanOrEqual(18);
    expect(m4k.padX).toBeGreaterThanOrEqual(14);
    expect(m4k.borderWidth).toBe(2);
    expect(m4k.borderRadius).toBe(10);
  });
});

describe('responsive utils - popup adaptive scaling, stacking & viewport clamping', () => {
  it('keeps scale=1 at 1920x1080 and continuously adapts popup px values at 1366x768 and 2560x1440', () => {
    const fhd = computePopupResponsivePlan({
      viewportWidth: 1920,
      viewportHeight: 1080,
      hostScale: 1,
      hostHeight: 32,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
    });
    expect(fhd.stackedPresets).toBe(false);
    expect(fhd.stackPanels).toBe(false);
    expect(fhd.scale).toBe(1);

    const laptop = computePopupResponsivePlan({
      viewportWidth: 1366,
      viewportHeight: 768,
      hostScale: 1,
      hostHeight: 32,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
    });
    expect(laptop.stackedPresets).toBe(false);
    expect(laptop.scale).toBe(0.85);

    const qhd = computePopupResponsivePlan({
      viewportWidth: 2560,
      viewportHeight: 1440,
      hostScale: 1,
      hostHeight: 32,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
    });
    expect(qhd.scale).toBe(1.333);
  });

  it('stacks presets on top and shrinks popup on narrow split-screen / zoomed viewports', () => {
    // 1366x768 at 150% zoom -> ~910x512 CSS px, datetime range + presets (~842px wide)
    const split = computePopupResponsivePlan({
      viewportWidth: 680,
      viewportHeight: 480,
      hostScale: 1,
      hostHeight: 30,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
      naturalWidth: 680,
      naturalHeight: 340,
    });
    expect(split.stackedPresets).toBe(true);
    expect(split.scale).toBeLessThan(1);
    expect(split.scale).toBeGreaterThanOrEqual(0.72);

    // Ultra-narrow 520px viewport stacks both presets and dual calendar panels
    const ultraNarrow = computePopupResponsivePlan({
      viewportWidth: 520,
      viewportHeight: 600,
      hostScale: 1,
      hostHeight: 30,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
    });
    expect(ultraNarrow.stackedPresets).toBe(true);
    expect(ultraNarrow.stackPanels).toBe(true);
  });

  it('scales popup proportionally for FRM transform-scaled big screens and 4K viewports while fitting viewport', () => {
    const frmScaled = computePopupResponsivePlan({
      viewportWidth: 2560,
      viewportHeight: 1440,
      hostScale: 1.4,
      hostHeight: 32,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
    });
    expect(frmScaled.scale).toBe(1.4);

    const native4k = computePopupResponsivePlan({
      viewportWidth: 3840,
      viewportHeight: 2160,
      hostScale: 1,
      hostHeight: 48,
      enablePresets: true,
      isSingleMode: false,
      valueType: 'date',
      presetWidth: 112,
    });
    expect(native4k.scale).toBe(1.5);
  });

  it('clamps overflowing popup coordinates inside viewport and flips upward when space above exists', () => {
    // Popup overflows right edge and bottom edge on a 1024x600 screen
    const delta = computeViewportClampDelta(
      { left: 600, top: 400, right: 1180, bottom: 720, width: 580, height: 320 },
      { left: 600, top: 360, right: 900, bottom: 392, width: 300, height: 32 },
      1024,
      600,
      8
    );
    // Shifted left so right <= 1024 - 8 = 1016
    expect(600 + delta.dx + 580).toBeLessThanOrEqual(1016);
    expect(600 + delta.dx).toBeGreaterThanOrEqual(8);
    // Flipped above trigger (top 360 - 4 - 320 = 36 >= 8)
    expect(400 + delta.dy).toBe(36);
  });
});
