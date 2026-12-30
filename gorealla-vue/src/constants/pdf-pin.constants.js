// src/constants/pdf-pin.constants.js

// Pin Colors with hex values (matching backend enum)
export const PIN_COLORS = {
  RED: { name: 'RED', hex: '#FF0000', display: 'Red' },
  YELLOW: { name: 'YELLOW', hex: '#FFFF00', display: 'Yellow' },
  ORANGE: { name: 'ORANGE', hex: '#FFA500', display: 'Orange' },
  GREEN: { name: 'GREEN', hex: '#008000', display: 'Green' },
  BLUE: { name: 'BLUE', hex: '#0000FF', display: 'Blue' }
}

// Pin Status
export const PIN_STATUS = {
  ACTIVE: 'ACTIVE',
  RESOLVED: 'RESOLVED',
  ARCHIVED: 'ARCHIVED'
}

// Pin Types with node status mapping
export const PIN_TYPES = {
  ISSUE: {
    name: 'ISSUE',
    display: 'Issue',
    defaultNodeStatus: 'Blocked',
    updatesNodeStatus: true
  },
  IN_PROGRESS: {
    name: 'IN_PROGRESS',
    display: 'In Progress',
    defaultNodeStatus: 'In Progress',
    updatesNodeStatus: true
  },
  COMPLETE: {
    name: 'COMPLETE',
    display: 'Complete',
    defaultNodeStatus: 'Completed',
    updatesNodeStatus: true
  },
  NOTE: {
    name: 'NOTE',
    display: 'Note',
    defaultNodeStatus: null,
    updatesNodeStatus: false
  }
}

// Default pin settings
export const PIN_DEFAULTS = {
  SIZE: 24, // Default pin size in pixels
  TOUCH_SIZE: 44, // Touch target size for mobile
  LONG_PRESS_DURATION: 1000, // 1 second for long press
  COLOR: PIN_COLORS.RED,
  TYPE: PIN_TYPES.NOTE,
  STATUS: PIN_STATUS.ACTIVE
}

// Pin positioning constants
export const PIN_POSITIONING = {
  OFFSET_X: 12, // Half of pin size for center positioning
  OFFSET_Y: 12,
  MIN_DISTANCE: 30, // Minimum distance between pins
  SNAP_THRESHOLD: 10 // Pixel threshold for snapping
}

// PDF viewer constants
export const PDF_VIEWER = {
  MIN_SCALE: 0.25,
  MAX_SCALE: 5.0,
  SCALE_STEP: 0.25,
  DEFAULT_SCALE: 1.0
}

// Note constants
export const NOTE_CONSTANTS = {
  MAX_LENGTH: 2000,
  MIN_LENGTH: 1,
  PLACEHOLDER: 'Enter your note here...'
}

// ============================================
// SHAPE CONSTANTS (NEW)
// ============================================

// Shape Types
export const SHAPE_TYPES = {
  RECTANGLE: {
    value: 'rectangle',
    label: 'Rectangle',
    icon: 'crop_square',
    display: 'Rectangle'
  },
  SQUARE: {
    value: 'square',
    label: 'Square',
    icon: 'crop_square',
    display: 'Square'
  },
  CIRCLE: {
    value: 'circle',
    label: 'Circle',
    icon: 'circle',
    display: 'Circle'
  },
  TRIANGLE: {
    value: 'triangle',
    label: 'Triangle',
    icon: 'change_history',
    display: 'Triangle'
  }
}

// Fill Patterns for Shapes
export const FILL_PATTERNS = {
  SOLID: { value: 'solid', label: 'Solid', display: 'Solid' },
  STRIPED: { value: 'striped', label: 'Striped', display: 'Striped' },
  DOTTED: { value: 'dotted', label: 'Dotted', display: 'Dotted' },
  NONE: { value: 'none', label: 'No Fill', display: 'Transparent' }
}

// Shape Colors (for fill and stroke)
export const SHAPE_COLORS = {
  RED: { value: '#FF0000', label: 'Red', name: 'RED' },
  BLUE: { value: '#0000FF', label: 'Blue', name: 'BLUE' },
  GREEN: { value: '#00FF00', label: 'Green', name: 'GREEN' },
  YELLOW: { value: '#FFFF00', label: 'Yellow', name: 'YELLOW' },
  ORANGE: { value: '#FFA500', label: 'Orange', name: 'ORANGE' },
  BLACK: { value: '#000000', label: 'Black', name: 'BLACK' },
  WHITE: { value: '#FFFFFF', label: 'White', name: 'WHITE' },
  PURPLE: { value: '#800080', label: 'Purple', name: 'PURPLE' },
  CYAN: { value: '#00FFFF', label: 'Cyan', name: 'CYAN' },
  TRANSPARENT: { value: 'transparent', label: 'Transparent', name: 'TRANSPARENT' }
}

// Shape Defaults
export const SHAPE_DEFAULTS = {
  FILL_COLOR: '#FF0000',
  FILL_PATTERN: 'solid',
  STROKE_COLOR: '#000000',
  STROKE_WIDTH: 2,
  OPACITY: 0.3,
  MIN_SIZE: 20,  // Minimum width/height in pixels
  TYPE: SHAPE_TYPES.RECTANGLE.value
}

// Shape Positioning
export const SHAPE_POSITIONING = {
  MIN_WIDTH: 20,
  MIN_HEIGHT: 20,
  DEFAULT_WIDTH: 100,
  DEFAULT_HEIGHT: 80,
  SNAP_THRESHOLD: 5 // Pixel threshold for snapping to edges
}

// Interaction Modes - Update existing or add if missing
export const INTERACTION_MODES = {
  VIEW: 'view',
  PIN: 'pin',
  SHAPE: 'shape',  // NEW
  SELECT: 'select',
  EDIT: 'edit',
  PAN: 'pan'
}

// Shape Status (similar to pin status)
export const SHAPE_STATUS = {
  ACTIVE: 'ACTIVE',
  RESOLVED: 'RESOLVED',
  ARCHIVED: 'ARCHIVED'
}
