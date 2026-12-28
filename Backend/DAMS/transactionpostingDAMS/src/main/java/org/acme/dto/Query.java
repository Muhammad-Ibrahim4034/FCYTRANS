
package org.acme.dto;

import java.util.Arrays;
import java.util.List;

public class Query 
{

    private final String queryString;
    private final List<Object> params;

    public Query(String queryString, Object... params) 
    {
        this.queryString = queryString;
        this.params = Arrays.asList(params);
    }

    public String getQueryString() 
    {
        return queryString;
    }

    public List<Object> getParams() 
    {
        return params;
    }
}
