package org.cytoscape.equations;

/*
 * #%L
 * Cytoscape Equations API (equations-api)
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

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.cytoscape.model.CyColumn;
import org.cytoscape.model.CyRow;
import org.cytoscape.model.CyTable;
import org.junit.Test;


public class EquationUtilTest {
	@Test
	public void testAttribNameAsReferenceWithSimpleName() {
		assertEquals("attribNameAsReference failed!", "$simple",
			     EquationUtil.attribNameAsReference("simple"));
	}

	@Test
	public void testAttribNameAsReferenceWithComplexName() {
		assertEquals("attribNameAsReference failed!", "${not\\ so\\ simple}",
			     EquationUtil.attribNameAsReference("not so simple"));
	}

	@Test(expected=Exception.class)
	public void testAttribNameAsReferenceWithEmptyName() {
		EquationUtil.attribNameAsReference("");
	}

	@Test
	public void testDoubleToLongWithValidArgument() {
		assertEquals("doubleToLong() failed!", 12L, EquationUtil.doubleToLong(12.3));
	}

	@Test
	public void testDoubleToLongWithNegativeValidArgument() {
		assertEquals("doubleToLong() failed!", -13L, EquationUtil.doubleToLong(-12.3));
	}

	@Test(expected=IllegalArgumentException.class)
	public void testDoubleToLongWithInvalidArgument() {
		EquationUtil.doubleToLong(Double.MAX_VALUE);
	}
	
	private static Equation equation(String text, Class<?> type) {
		return new Equation(text, Set.of(), Map.of(), new Object[0], new int[0], type);
	}
	
	private static CyRow tableWithEquation(Class<?> columnType, Equation saved) {
		var column = mock(CyColumn.class);
		when(column.getName()).thenReturn("value");
		doReturn(columnType).when(column).getType();
		var row = mock(CyRow.class);
		when(row.getRaw("value")).thenReturn(saved);
		var table = mock(CyTable.class);
		when(table.getColumns()).thenReturn(List.of(column));
		when(table.getAllRows()).thenReturn(List.of(row));
		
		var compiler = mock(EquationCompiler.class);
		var compiled = equation(saved.toString(), String.class);
		var errorFunction = equation("=ERROR(\"Equation result type is String, column type is Integer.\")", String.class);
		var errorEquation = equation(saved.toString(), Long.class);
		when(compiler.compile(eq(saved.toString()), any())).thenReturn(true);
		// Like the real compiler, getErrorEquation() leaves its own =ERROR() equation as the last one compiled
		when(compiler.getEquation()).thenReturn(compiled);
		when(compiler.getErrorEquation(eq(saved.toString()), any(), anyString())).thenAnswer(inv -> {
			when(compiler.getEquation()).thenReturn(errorFunction);
			return errorEquation;
		});
		
		EquationUtil.refreshEquations(table, compiler);
		return row;
	}
	
	@Test
	public void testRefreshEquationsKeepsErrorEquationOfColumnType() { // CYTOSCAPE-13114
		var saved = equation("=\"1.234\"", Long.class);
		var row = tableWithEquation(Integer.class, saved);
		verify(row).set(eq("value"), argThat(v -> v instanceof Equation e && e.getType() == Long.class 
				&& e.toString().equals(saved.toString())));
	}
	
	@Test
	public void testRefreshEquationsSetsCompatibleEquation() {
		var saved = equation("=\"abc\"", String.class);
		var row = tableWithEquation(String.class, saved);
		verify(row).set(eq("value"), argThat(v -> v instanceof Equation e && e.getType() == String.class));
	}
}
