package org.acme.dto;

import java.util.ArrayList;
import java.util.List;

public class QueryBatch 
{
    List<Query> queries = new ArrayList<>();

    public List<Query> getQueries() 
    {
        return queries;
    }

    public void setQueries(List<Query> queries) 
    {
        this.queries = queries;
    }

    public void AddQuery(Query query)
    {
        this.queries.add(query);
    }
}
