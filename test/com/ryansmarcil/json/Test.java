package com.ryansmarcil.json;

public class Test
{
	public static void main(final String[] args)
	{
		final String json = 
		"""
		{
			"abc": +123.0e-1
		}
		""";

		System.out.println( Json.validateObject(json) ? "t" : "f");
	}
}
