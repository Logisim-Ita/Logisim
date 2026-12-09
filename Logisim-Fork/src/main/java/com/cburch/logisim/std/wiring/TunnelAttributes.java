/* Copyright (c) 2010, Carl Burch. License information is located in the
 * com.cburch.logisim.Main source code and at www.cburch.com/logisim/. */

package com.cburch.logisim.std.wiring;

import java.awt.Color;
import java.awt.Font;
import java.util.Arrays;
import java.util.List;

import com.cburch.logisim.LogisimVersion;
import com.cburch.logisim.Main;
import com.cburch.logisim.circuit.Strings;
import com.cburch.logisim.comp.TextField;
import com.cburch.logisim.instance.StdAttr;
import com.cburch.logisim.data.*;

class TunnelAttributes extends AbstractAttributeSet {
	// Creazione proprità "modalità micro"
	public static final AttributeOption ATTR_NORMAL = new AttributeOption("NormalMode",
			Strings.getter("tunnelnormal"));
	public static final AttributeOption ATTR_MICRO = new AttributeOption("MicroMode",
			Strings.getter("tunnelmicro"));
	public static final Attribute<AttributeOption> ATTR_MODE = Attributes.forOption("selectedMode",
			Strings.getter("tunnelmode"),
			new AttributeOption[] { ATTR_NORMAL, ATTR_MICRO });
	// Cores do túnel: no modo "Tema" segue as cores do tema BadVision; no modo "Personalizado"
	// usa as três cores abaixo (ficam salvas no .circ só quando diferem do padrão).
	public static final AttributeOption ATTR_COLORS_THEME = new AttributeOption("theme",
			Strings.getter("tunnelcolorstheme"));
	public static final AttributeOption ATTR_COLORS_CUSTOM = new AttributeOption("custom",
			Strings.getter("tunnelcolorscustom"));
	public static final Attribute<AttributeOption> ATTR_COLOR_MODE = Attributes.forOption("tunnelColorMode",
			Strings.getter("tunnelcolormode"), new AttributeOption[] { ATTR_COLORS_THEME, ATTR_COLORS_CUSTOM });
	public static final Attribute<Color> ATTR_FILL = Attributes.forColor("tunnelFill",
			Strings.getter("tunnelfillcolor"));
	public static final Attribute<Color> ATTR_LINE = Attributes.forColor("tunnelLine",
			Strings.getter("tunnellinecolor"));
	public static final Attribute<Color> ATTR_TEXT = Attributes.forColor("tunnelText",
			Strings.getter("tunneltextcolor"));
	private static final List<Attribute<?>> ATTRIBUTES = Arrays.asList(new Attribute<?>[] { StdAttr.FACING,
			StdAttr.WIDTH, StdAttr.LABEL, StdAttr.LABEL_FONT, ATTR_MODE, ATTR_COLOR_MODE, ATTR_FILL, ATTR_LINE,
			ATTR_TEXT });

	private Direction facing;
	private BitWidth width;
	private String label;
	private Font labelFont;
	private Bounds offsetBounds;
	private int labelX;
	private int labelY;
	private int labelHAlign;
	private int labelVAlign;
	private boolean mode;
	private boolean customColors;
	private Color fillColor = Color.WHITE;
	private Color lineColor = Color.BLACK;
	private Color textColor = Color.BLACK;

	public TunnelAttributes() {
		facing = Direction.EAST;
		width = BitWidth.ONE;
		label = "tunnel";
		labelFont = StdAttr.DEFAULT_LABEL_FONT;
		offsetBounds = null;
		mode = true;
		configureLabel();
	}

	private void configureLabel() {
		Direction facing = this.facing;
		int x;
		int y;
		int halign;
		int valign;
		int margin = Tunnel.ARROW_MARGIN;
		if (facing == Direction.NORTH) {
			x = 0;
			y = margin;
			halign = TextField.H_CENTER;
			valign = TextField.V_TOP;
		} else if (facing == Direction.SOUTH) {
			x = 0;
			y = -margin;
			halign = TextField.H_CENTER;
			valign = TextField.V_BOTTOM;
		} else if (facing == Direction.EAST) {
			x = -margin;
			y = 0;
			halign = TextField.H_RIGHT;
			valign = TextField.V_CENTER_OVERALL;
		} else {
			x = margin;
			y = 0;
			halign = TextField.H_LEFT;
			valign = TextField.V_CENTER_OVERALL;
		}
		labelX = x;
		labelY = y;
		labelHAlign = halign;
		labelVAlign = valign;
	}

	@Override
	protected void copyInto(AbstractAttributeSet destObj) {
		; // nothing to do
	}

	@Override
	public List<Attribute<?>> getAttributes() {
		return ATTRIBUTES;
	}

	boolean isCustomColors() {
		return customColors;
	}

	Color getFillColor() {
		return fillColor;
	}

	Color getLineColor() {
		return lineColor;
	}

	Color getTextColor() {
		return textColor;
	}

	boolean getMode() {
		return mode;
	}

	Direction getFacing() {
		return facing;
	}

	Font getFont() {
		return labelFont;
	}

	String getLabel() {
		return label;
	}

	int getLabelHAlign() {
		return labelHAlign;
	}

	int getLabelVAlign() {
		return labelVAlign;
	}

	int getLabelX() {
		return labelX;
	}

	int getLabelY() {
		return labelY;
	}

	Bounds getOffsetBounds() {
		return offsetBounds;
	}

	@Override
	public <V> V getValue(Attribute<V> attr) {
		if (attr == StdAttr.FACING)
			return (V) facing;
		if (attr == StdAttr.WIDTH)
			return (V) width;
		if (attr == StdAttr.LABEL)
			return (V) label;
		if (attr == StdAttr.LABEL_FONT)
			return (V) labelFont;
		if (attr == ATTR_MODE) {
			return (V) (mode ? ATTR_NORMAL : ATTR_MICRO);
		}
		if (attr == ATTR_COLOR_MODE)
			return (V) (customColors ? ATTR_COLORS_CUSTOM : ATTR_COLORS_THEME);
		if (attr == ATTR_FILL)
			return (V) fillColor;
		if (attr == ATTR_LINE)
			return (V) lineColor;
		if (attr == ATTR_TEXT)
			return (V) textColor;
		return null;
	}

	boolean setOffsetBounds(Bounds value) {
		Bounds old = offsetBounds;
		boolean same = old == null ? value == null : old.equals(value);
		if (!same) {
			offsetBounds = value;
		}
		return !same;
	}

	@Override
	public <V> void setValue(Attribute<V> attr, V value) {
		// As cores não mudam o tamanho do túnel: não invalida os limites.
		if (attr == ATTR_COLOR_MODE || attr == ATTR_FILL || attr == ATTR_LINE || attr == ATTR_TEXT) {
			if (attr == ATTR_COLOR_MODE) {
				customColors = (value == ATTR_COLORS_CUSTOM);
			} else if (value instanceof Color) {
				Color c = (Color) value;
				if (attr == ATTR_FILL)
					fillColor = c;
				else if (attr == ATTR_LINE)
					lineColor = c;
				else
					textColor = c;
			} else {
				throw new IllegalArgumentException("invalid color value");
			}
			fireAttributeValueChanged(attr, value);
			return;
		}

		if (attr == StdAttr.FACING) {
			facing = (Direction) value;
			configureLabel();
		} else if (attr == StdAttr.WIDTH) {
			width = (BitWidth) value;
		} else if (attr == StdAttr.LABEL) {
			label = (String) value;
		} else if (attr == StdAttr.LABEL_FONT) {
			labelFont = (Font) value;
		} else if (attr == ATTR_MODE) {
			mode = (value == ATTR_NORMAL) ? true : false;
		} else {
			throw new IllegalArgumentException("unknown attribute");
		}
		offsetBounds = null;
		fireAttributeValueChanged(attr, value);
	}
}
