package org.cytoscape.view.presentation.property;

/*
 * #%L
 * Cytoscape Presentation API (presentation-api)
 * $Id:$
 * $HeadURL:$
 * %%
 * Copyright (C) 2006 - 2021 The Cytoscape Consortium
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as 
 * published by the Free Software Foundation, either version 2.1 of the 
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Lesser Public License for more details.
 * 
 * You should have received a copy of the GNU General Lesser Public 
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/lgpl-2.1.html>.
 * #L%
 */

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.cytoscape.model.CyIdentifiable;
import org.cytoscape.view.model.AbstractVisualProperty;
import org.cytoscape.view.model.DiscreteRange;
import org.cytoscape.view.presentation.property.values.AbstractVisualPropertyValue;
import org.cytoscape.view.presentation.property.values.NodeShape;

/**
 * Visual Property for {@link NodeShape} values.
 * This implementation provides basic default shapes. Other shapes can be
 * provided by the rendering engine.
 * 
 * @CyAPI.Final.Class
 * @CyAPI.InModule presentation-api
 */
public final class NodeShapeVisualProperty extends AbstractVisualProperty<NodeShape> {


	/** Rectangular shape. */
	public static final NodeShape RECTANGLE = new NodeShapeImpl("Rectangle", "RECTANGLE");
	/** Rectangular shape with rounded corners. */
	public static final NodeShape ROUND_RECTANGLE = new NodeShapeImpl("Round Rectangle", "ROUND_RECTANGLE");
	/** Triangular shape. */
	public static final NodeShape TRIANGLE = new NodeShapeImpl("Triangle", "TRIANGLE");
	/** Parallelogram shape. */
	public static final NodeShape PARALLELOGRAM = new NodeShapeImpl("Parallelogram", "PARALLELOGRAM");
	/** Diamond shape. */
	public static final NodeShape DIAMOND = new NodeShapeImpl("Diamond", "DIAMOND");
	/** Ellipse shape. */
	public static final NodeShape ELLIPSE = new NodeShapeImpl("Ellipse", "ELLIPSE");
	/** Hexagonal shape. */
	public static final NodeShape HEXAGON = new NodeShapeImpl("Hexagon", "HEXAGON");
	/** Octagonal shape. */
	public static final NodeShape OCTAGON = new NodeShapeImpl("Octagon", "OCTAGON");
	/** Triangular shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_TRIANGLE = new NodeShapeImpl("Round Triangle", "ROUND_TRIANGLE");
	/** Diamond shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_DIAMOND = new NodeShapeImpl("Round Diamond", "ROUND_DIAMOND");
	/** Pentagonal shape. @since 3.11 */
	public static final NodeShape PENTAGON = new NodeShapeImpl("Pentagon", "PENTAGON");
	/** Pentagonal shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_PENTAGON = new NodeShapeImpl("Round Pentagon", "ROUND_PENTAGON");
	/** Hexagonal shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_HEXAGON = new NodeShapeImpl("Round Hexagon", "ROUND_HEXAGON");
	/** Heptagonal shape. @since 3.11 */
	public static final NodeShape HEPTAGON = new NodeShapeImpl("Heptagon", "HEPTAGON");
	/** Heptagonal shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_HEPTAGON = new NodeShapeImpl("Round Heptagon", "ROUND_HEPTAGON");
	/** Octagonal shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_OCTAGON = new NodeShapeImpl("Round Octagon", "ROUND_OCTAGON");
	/** Tag shape: a rectangle with a point on the right side. @since 3.11 */
	public static final NodeShape TAG = new NodeShapeImpl("Tag", "TAG");
	/** Tag shape with rounded corners. @since 3.11 */
	public static final NodeShape ROUND_TAG = new NodeShapeImpl("Round Tag", "ROUND_TAG");

	private static final DiscreteRange<NodeShape> NODE_SHAPE_RANGE;

	private static final Map<String, NodeShape> DEFAULT_SHAPES;

	static {
		DEFAULT_SHAPES = new HashMap<>();
		DEFAULT_SHAPES.put(RECTANGLE.getSerializableString().toUpperCase(), RECTANGLE);
		DEFAULT_SHAPES.put(ROUND_RECTANGLE.getSerializableString().toUpperCase(), ROUND_RECTANGLE);
		DEFAULT_SHAPES.put(TRIANGLE.getSerializableString().toUpperCase(), TRIANGLE);
		DEFAULT_SHAPES.put(PARALLELOGRAM.getSerializableString().toUpperCase(), PARALLELOGRAM);
		DEFAULT_SHAPES.put(DIAMOND.getSerializableString().toUpperCase(), DIAMOND);
		DEFAULT_SHAPES.put(ELLIPSE.getSerializableString().toUpperCase(), ELLIPSE);
		DEFAULT_SHAPES.put(HEXAGON.getSerializableString().toUpperCase(), HEXAGON);
		DEFAULT_SHAPES.put(OCTAGON.getSerializableString().toUpperCase(), OCTAGON);
		DEFAULT_SHAPES.put(ROUND_TRIANGLE.getSerializableString().toUpperCase(), ROUND_TRIANGLE);
		DEFAULT_SHAPES.put(ROUND_DIAMOND.getSerializableString().toUpperCase(), ROUND_DIAMOND);
		DEFAULT_SHAPES.put(PENTAGON.getSerializableString().toUpperCase(), PENTAGON);
		DEFAULT_SHAPES.put(ROUND_PENTAGON.getSerializableString().toUpperCase(), ROUND_PENTAGON);
		DEFAULT_SHAPES.put(ROUND_HEXAGON.getSerializableString().toUpperCase(), ROUND_HEXAGON);
		DEFAULT_SHAPES.put(HEPTAGON.getSerializableString().toUpperCase(), HEPTAGON);
		DEFAULT_SHAPES.put(ROUND_HEPTAGON.getSerializableString().toUpperCase(), ROUND_HEPTAGON);
		DEFAULT_SHAPES.put(ROUND_OCTAGON.getSerializableString().toUpperCase(), ROUND_OCTAGON);
		DEFAULT_SHAPES.put(TAG.getSerializableString().toUpperCase(), TAG);
		DEFAULT_SHAPES.put(ROUND_TAG.getSerializableString().toUpperCase(), ROUND_TAG);
		// Keys of older versions of Cytoscape:
		DEFAULT_SHAPES.put("RECT", RECTANGLE);
		DEFAULT_SHAPES.put("ROUNDRECT", ROUND_RECTANGLE);
		DEFAULT_SHAPES.put("ROUND_RECT", ROUND_RECTANGLE);
		// Regular XGMML keys:
		DEFAULT_SHAPES.put("BOX", RECTANGLE);
		DEFAULT_SHAPES.put("CIRCLE", ELLIPSE);
		DEFAULT_SHAPES.put("VER_ELLIPSIS", ELLIPSE);
		DEFAULT_SHAPES.put("HOR_ELLIPSIS", ELLIPSE);
		DEFAULT_SHAPES.put("RHOMBUS", PARALLELOGRAM);
		// Cytoscape.js names that differ from the keys above (case is ignored):
		DEFAULT_SHAPES.put("ROUND-RECTANGLE", ROUND_RECTANGLE);
		DEFAULT_SHAPES.put("ROUNDRECTANGLE", ROUND_RECTANGLE);
		DEFAULT_SHAPES.put("ROUND-TRIANGLE", ROUND_TRIANGLE);
		DEFAULT_SHAPES.put("ROUND-DIAMOND", ROUND_DIAMOND);
		DEFAULT_SHAPES.put("ROUND-PENTAGON", ROUND_PENTAGON);
		DEFAULT_SHAPES.put("ROUND-HEXAGON", ROUND_HEXAGON);
		DEFAULT_SHAPES.put("ROUND-HEPTAGON", ROUND_HEPTAGON);
		DEFAULT_SHAPES.put("ROUND-OCTAGON", ROUND_OCTAGON);
		DEFAULT_SHAPES.put("ROUND-TAG", ROUND_TAG);
		DEFAULT_SHAPES.put("RHOMBOID", PARALLELOGRAM);

		NODE_SHAPE_RANGE = new DiscreteRange<>(NodeShape.class, new HashSet<>(DEFAULT_SHAPES.values()));
	}

	/**
	 * Constructor.
	 * @param defaultValue The default NodeShape value.
	 * @param id A machine readable string identifying this visual property used for XML serialization. 
	 * @param displayName A human readable string used for displays and user interfaces. 
	 * @param modelDataType The model data type associated with this visual property, e.g. CyNode, CyEdge, or CyNetwork. 
	 */
	public NodeShapeVisualProperty(NodeShape defaultValue, String id, String displayName, Class<? extends CyIdentifiable> modelDataType) {
		super(defaultValue, NODE_SHAPE_RANGE, id, displayName, modelDataType);
	}

	@Override
	public String toSerializableString(NodeShape value) {
		return value.getSerializableString();
	}

	@Override
	public NodeShape parseSerializableString(final String value) {
		NodeShape shape = null;
		
		if (value != null)
			shape = DEFAULT_SHAPES.get(value.toUpperCase());
		
		if (shape == null) {
			// Try to find the shape in the range (it might have been added by a private visual lexicon)
			for (final NodeShape ns : NODE_SHAPE_RANGE.values()) {
				if (ns.getSerializableString().equalsIgnoreCase(value)) {
					shape = ns;
					break;
				}
			}
		}
		
		return shape;
	}

	/**
	 * Returns true if the specified shape is one of the possible default shape values.
	 * @param shape the node shape to be checked.
	 * @return True if the specified shape is one of the possible default shape values.
	 */
	public static boolean isDefaultShape(final NodeShape shape) {
		for(NodeShape s: DEFAULT_SHAPES.values()) {
			if(shape.equals(s))
				return true;
		}
		return false;
	}

	private static final class NodeShapeImpl extends AbstractVisualPropertyValue implements NodeShape {
		public NodeShapeImpl(final String displayName, final String serializableString) {
			super(displayName, serializableString);
		}
	}
}
