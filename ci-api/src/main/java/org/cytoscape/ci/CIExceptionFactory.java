package org.cytoscape.ci;

import jakarta.ws.rs.WebApplicationException;

import org.cytoscape.ci.model.CIError;

/**
 * 
 * @author David Otasek (dotasek.dev@gmail.com)
 *
 */
public interface CIExceptionFactory {
	public WebApplicationException getCIException(int httpStatus, CIError[] errors);
	public <K> WebApplicationException getCIException(int httpStatus, K data, CIError[] errors);
}
