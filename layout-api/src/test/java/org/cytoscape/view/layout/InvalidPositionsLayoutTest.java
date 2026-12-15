package org.cytoscape.view.layout;

/*
 * #%L
 * Cytoscape Layout API (layout-api)
 * $Id:$
 * $HeadURL:$
 * %%
 * Copyright (C) 2026 The Cytoscape Consortium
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

import static org.cytoscape.view.presentation.property.BasicVisualLexicon.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.cytoscape.model.CyEdge;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNode;
import org.cytoscape.model.CyRow;
import org.cytoscape.model.CyTable;
import org.cytoscape.view.model.CyNetworkView;
import org.cytoscape.view.model.View;
import org.cytoscape.view.model.VisualProperty;
import org.cytoscape.work.TaskMonitor;
import org.junit.Before;
import org.junit.Test;

/**
 * Running a layout has to repair a network that has node positions that are NaN or infinite.
 */
@SuppressWarnings("unchecked")
public class InvalidPositionsLayoutTest {

	private static final double NAN = Double.NaN;
	private static final double INF = Double.POSITIVE_INFINITY;
	private static final double DELTA = 1e-9;

	private CyNetwork network;
	private CyNetworkView networkView;
	private TaskMonitor taskMonitor;
	private final List<CyNode> nodes = new ArrayList<>();
	private final List<View<CyNode>> views = new ArrayList<>();

	@Before
	public void setUp() {
		taskMonitor = mock(TaskMonitor.class);
		network = mock(CyNetwork.class);
		networkView = mock(CyNetworkView.class);

		CyRow row = mock(CyRow.class);
		when(row.getTable()).thenReturn(mock(CyTable.class));
		when(network.getRow(any(), any())).thenReturn(row);
		when(network.getNodeList()).thenReturn(nodes);
		when(network.getAdjacentEdgeList(any(), any(CyEdge.Type.class))).thenReturn(Collections.emptyList());

		when(networkView.getModel()).thenReturn(network);
		when(networkView.getNodeViews()).thenReturn(views);
		when(networkView.getVisualProperty(NETWORK_SCALE_FACTOR)).thenReturn(1.0);
		when(networkView.getVisualProperty(NETWORK_WIDTH)).thenReturn(1000.0);
		when(networkView.getVisualProperty(NETWORK_HEIGHT)).thenReturn(1000.0);
	}

	@Test
	public void testAllValid() {
		addNodes(new double[][] {{100, 200, 1}, {200, 400, 2}, {300, 900, 3}});
		run(new RowLayout(true));
		// The centroid is still (200, 500), and Z isn't changed
		assertPositions(new double[][] {{190, 500, 1}, {200, 500, 2}, {210, 500, 3}});
	}

	@Test
	public void testAllValidWithoutRecenter() {
		addNodes(new double[][] {{100, 200, 1}, {200, 400, 2}, {300, 900, 3}});
		run(new RowLayout(false));
		assertPositions(new double[][] {{0, 0, 1}, {10, 0, 2}, {20, 0, 3}});
	}

	@Test
	public void testAllInvalid() {
		addNodes(new double[][] {{NAN, NAN, NAN}, {INF, -INF, INF}, {NAN, 5, 0}});
		run(new RowLayout(true));
		// There's no old centroid, so the result of the layout is kept as it is
		assertPositions(new double[][] {{0, 0, 0}, {10, 0, 0}, {20, 0, 0}});
	}

	@Test
	public void testOneInvalid() {
		for (double invalid : new double[] {NAN, INF, -INF}) {
			views.clear();
			nodes.clear();
			addNodes(new double[][] {{100, 200, 0}, {invalid, invalid, invalid}, {300, 400, 0}});
			run(new RowLayout(true));
			// The centroid of the two valid nodes is (200, 300)
			assertPositions(new double[][] {{190, 300, 0}, {200, 300, 0}, {210, 300, 0}});
		}
	}

	/** Some layouts, such as the grid, calculate the new positions from the old ones */
	@Test
	public void testLayoutOnlySeesValidPositions() {
		addNodes(new double[][] {{100, 200, 0}, {NAN, 7, NAN}, {300, 400, 0}});
		run(new AbstractLayoutTask("test", networkView, Collections.emptySet(), null, null) {
			{ recenter = false; }
			@Override
			protected void doLayout(TaskMonitor taskMonitor) {
				assertPositions(new double[][] {{100, 200, 0}, {200, 7, 0}, {300, 400, 0}});
			}
		});
	}

	/** One node that's still invalid after the layout shouldn't affect the others */
	@Test
	public void testLayoutThatMakesInvalidPosition() {
		addNodes(new double[][] {{100, 200, 0}, {200, 300, 0}, {300, 400, 0}});
		run(new RowLayout(true) {
			@Override
			protected void doLayout(TaskMonitor taskMonitor) {
				super.doLayout(taskMonitor);
				views.get(2).setVisualProperty(NODE_X_LOCATION, NAN);
			}
		});
		assertPositions(new double[][] {{195, 300, 0}, {205, 300, 0}, {NAN, 300, 0}});
	}

	@Test
	public void testOnlySomeNodesLaidOut() {
		addNodes(new double[][] {{100, 200, 0}, {300, 400, 0}, {NAN, NAN, 0}, {7, 8, 0}});
		run(new RowLayout(true, new HashSet<>(views.subList(0, 2))));
		assertPositions(new double[][] {{195, 300, 0}, {205, 300, 0}, {200, 300, 0}, {7, 8, 0}});
	}

	/** Partitions with one node aren't laid out, only moved, so they depend on the old positions */
	@Test
	public void testSingleNodePartitions() {
		double[][][] cases = {
			{{NAN, NAN, NAN}, {NAN, NAN, NAN}, {NAN, NAN, NAN}},
			{{NAN, NAN, 0}, {100, 200, 0}, {300, 400, 0}}
		};
		for (double[][] positions : cases) {
			views.clear();
			nodes.clear();
			addNodes(positions);
			run(new AbstractPartitionLayoutTask("test", false, networkView, Collections.emptySet(), null, null) {
				@Override
				public void layoutPartition(LayoutPartition partition) {}
			});

			Set<List<Double>> distinct = new HashSet<>();
			for (View<CyNode> view : views) {
				double x = view.getVisualProperty(NODE_X_LOCATION);
				double y = view.getVisualProperty(NODE_Y_LOCATION);
				assertTrue(Double.isFinite(x) && Double.isFinite(y));
				distinct.add(List.of(x, y));
			}
			assertEquals(3, distinct.size());
		}
	}

	private void run(AbstractLayoutTask task) {
		task.run(taskMonitor);
	}

	private void addNodes(double[][] positions) {
		for (double[] position : positions) {
			CyNode node = mock(CyNode.class);
			nodes.add(node);

			Map<VisualProperty<?>, Object> values = new HashMap<>();
			values.put(NODE_X_LOCATION, position[0]);
			values.put(NODE_Y_LOCATION, position[1]);
			values.put(NODE_Z_LOCATION, position[2]);
			values.put(NODE_WIDTH, 10.0);
			values.put(NODE_HEIGHT, 10.0);
			values.put(NODE_DEPTH, 0.0);
			values.put(NODE_VISIBLE, true);

			View<CyNode> view = mock(View.class);
			when(view.getModel()).thenReturn(node);
			when(view.getVisualProperty(any())).thenAnswer(i -> values.get(i.getArgument(0)));
			doAnswer(i -> values.put(i.getArgument(0), i.getArgument(1))).when(view).setVisualProperty(any(), any());
			views.add(view);
		}
	}

	private void assertPositions(double[][] expected) {
		for (int i = 0; i < expected.length; i++) {
			View<CyNode> view = views.get(i);
			assertEquals("x of node " + i, expected[i][0], view.getVisualProperty(NODE_X_LOCATION), DELTA);
			assertEquals("y of node " + i, expected[i][1], view.getVisualProperty(NODE_Y_LOCATION), DELTA);
			assertEquals("z of node " + i, expected[i][2], view.getVisualProperty(NODE_Z_LOCATION), DELTA);
		}
	}

	/** Puts the nodes in a row that starts at the origin */
	private class RowLayout extends AbstractLayoutTask {

		RowLayout(boolean recenter) {
			this(recenter, Collections.emptySet());
		}

		RowLayout(boolean recenter, Set<View<CyNode>> nodesToLayOut) {
			super("test", InvalidPositionsLayoutTest.this.networkView, nodesToLayOut, null, null);
			this.recenter = recenter;
		}

		@Override
		protected void doLayout(TaskMonitor taskMonitor) {
			double x = 0;
			for (View<CyNode> view : views) {
				if (nodesToLayOut.contains(view)) {
					view.setVisualProperty(NODE_X_LOCATION, x);
					view.setVisualProperty(NODE_Y_LOCATION, 0.0);
					x += 10;
				}
			}
		}
	}
}
