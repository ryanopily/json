package com.ryansmarcil.json;

import java.util.Iterator;

public class Json
{
	private enum State
	{
		EMPTY,
		OBJECT,
		KEY,
		KEY_ESCAPE,
		COLON,
		VALUE,
		STRING,
		STRING_ESCAPE,
		NUMBER,
		DECIMAL,
		EXPONENT,
		INTEGER,
		TRUE,
		FALSE,
		COMMA,
		ARRAY
	}

	public static boolean validateObject(final CharSequence charSequence)
	{
		State state = State.EMPTY;
		StringBuilder buffer = new StringBuilder(5);	

		for(int i = 0; i < charSequence.length(); i++)
		{
			final char next = charSequence.charAt(i);

			if(Character.isWhitespace(next))
			{
				continue;
			}

			switch(state)
			{
				case EMPTY:
					switch(next)
					{
						case '{':
							state = State.OBJECT;
							break;

						default:
							return false;
					}
					break;

				case OBJECT:
					switch(next)
					{
						case '"':
							state = State.KEY;
							break;

						case '}':
							return true;
 
						default:
							return false; 
					}
					break;

				case KEY:
					switch(next)
					{
						case '"':
							state = State.COLON;
							break;	

						case '\\':
							state = State.KEY_ESCAPE;
							break;

						default:
							break;
					}
					break;		
				
				case KEY_ESCAPE:
					switch(next)
					{
						case '"':
						case '\\':
							state = State.KEY;
							break;
						
						default:
							return false;
					}
					break;

				case COLON:
					switch(next)
					{
						case ':':
							state = State.VALUE;
							break;
						
						default:
							return false;
					}
					break;

				case VALUE:
					if(next == '"')
					{
						state = State.STRING;
					}
					else if(next == '+' || next == '-' || Character.isDigit(next) && next != '0')
					{
						state = State.NUMBER;
					}
					else if(next == '.')
					{
						state = State.DECIMAL;
					}
					else if(next == 't') 
					{
						state = State.TRUE;
						buffer.setLength(0);
					}
					else if(next == 'f')
					{
						state = State.FALSE;
						buffer.setLength(0);
					}
					else if(next == '{')
					{
						// TODO
					}
					else if(next == '[')
					{
						// TODO
					}
					else
					{
						return false;
					}
					break;

				case STRING:
					switch(next)
					{
						case '"':
							state = State.COMMA;
							break;

						case '\\':
							state = State.STRING_ESCAPE;
							break;

						default:
							break;
					}
					break;

				case STRING_ESCAPE:
					switch(next)
					{
						case '"':
						case '\\':
							state = State.KEY;
							break;

						default:
							return false;
					}
					break;

				case NUMBER:
					if(Character.isDigit(next))
					{
						state = State.NUMBER;
					}
					else if(next == '.')
					{
						state = State.DECIMAL;
					}
					else if(next == 'e' || next == 'E')
					{
						state = State.EXPONENT;
					}
					else if(next == ',')
					{
						state = State.OBJECT;
					}
					else if(next == '}')
					{
						return true;
					}	
					else
					{
						return false;
					}
					break;

				case DECIMAL:
					if(Character.isDigit(next))
					{
						state = State.DECIMAL;		
					}
					else if(next == 'e' || next == 'E')
					{
						state = State.EXPONENT;
					}
					else if(next == ',')
					{
						state = State.OBJECT;
					}
					else if(next == '}')
					{
						return true;
					}	
					else
					{
						return false;
					}
					break;

				case EXPONENT:
					if(next == '+' || next == '-' || Character.isDigit(next) && next != '0')
					{
						state = State.INTEGER;
					}
					else
					{
						return false;
					}
					break;

				case INTEGER:
					if(Character.isDigit(next))
					{
						state = State.INTEGER;
					}
					else if(next == ',')
					{
						state = State.OBJECT;
					}
					else if(next == '}')
					{
						return true;
					}
					else
					{
						return false;
					}	
					break;
					
				case TRUE:
					buffer.append(next);
					
					if("true".charAt(buffer.length() - 1) == next)
					{
						if(buffer.length() == 4)
						{
							state = State.COMMA;
							buffer.setLength(0);
						}
						else
						{
							state = State.TRUE;
						}
					}
					else
					{
						return false;
					}

					break;

				case FALSE:
					buffer.append(next);

					if("false".charAt(buffer.length() - 1) == next)
					{
						if(buffer.length() == 5)
						{
							state = State.COMMA;
							buffer.setLength(0);
						}
						else
						{
							state = State.FALSE;
						}
					}
					else
					{
						return false;
					}
	
					break;

				case COMMA:
					switch(next)
					{
						case ',':
							state = State.OBJECT;
							break;

						case '}':
							return true;

						default:
							return false;
					}
					break;

				default:
					return false;
			}	
		}

		return false;
	}
}
