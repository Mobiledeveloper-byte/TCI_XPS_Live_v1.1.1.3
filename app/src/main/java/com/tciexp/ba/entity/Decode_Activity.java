package com.tciexp.ba.entity;

public class Decode_Activity 
{
	private int d_id;
	private String decodeName;
	
	
	/**
	 * Default constructor
	 */
	public Decode_Activity()
	{
		this.d_id=1;
		this.decodeName="decode";
		
	}
	
	/** 
	 * Parameterized constructor
	 * @param id
	 * @param firstName
	 * @param lastName
	 */
	public Decode_Activity(final int id,final String decodeName)
	{
		this.d_id=id;
		this.decodeName=decodeName;
		
	}

	/**
	 * @return the id
	 */
	public int getId() 
	{
		return d_id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(int id) 
	{
		this.d_id = id;
	}

	/**
	 * @return the firstName
	 */
	public String getdecodeName() 
	{
		return decodeName;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setdecodeName(String decodeName) 
	{
		this.decodeName = decodeName;
	}

	/**
	 * @return the lastName
	 */
	

	@Override
	public String toString() {
		return "NameVO [id=" + d_id + ", firstName=" + decodeName + "]";
	}
	
}
