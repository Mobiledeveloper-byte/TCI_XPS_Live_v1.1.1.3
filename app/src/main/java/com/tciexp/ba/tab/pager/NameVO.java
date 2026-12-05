package com.tciexp.ba.tab.pager;

public class NameVO {
	private int id;
	private String firstName;
	private String lastName;
	private String PHOTO_YES_NO;

	/**
	 * Default constructor
	 */
	public NameVO()
	{
		this.id=1;
		this.firstName="XX";
		this.lastName="YY";
	}
	
	/** 
	 * Parameterized constructor
	 * @param id
	 * @param firstName
	 * @param lastName
	 */
	public NameVO(final int id,final String firstName,final String lastName,final String PHOTO_YES_NO)
	{
		this.id=id;
		this.firstName=firstName;
		this.lastName=lastName;
		this.PHOTO_YES_NO=PHOTO_YES_NO;
	}

	/**
	 * @return the id
	 */
	public int getId() 
	{
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(int id) 
	{
		this.id = id;
	}

	/**
	 * @return the firstName
	 */
	public String getFirstName() 
	{
		return firstName;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setFirstName(String firstName) 
	{
		this.firstName = firstName;
	}

	/**
	 * @return the lastName
	 */
	public String getLastName() 
	{
		return lastName;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setLastName(String lastName) 
	{
		this.lastName = lastName;
	}


	public String getPHOTO_YES_NO() {
		return PHOTO_YES_NO;
	}

	public void setPHOTO_YES_NO(String PHOTO_YES_NO) {
		this.PHOTO_YES_NO = PHOTO_YES_NO;
	}

	@Override
	public String toString() {
		return "NameVO [id=" + id + ", firstName=" + firstName + ", lastName="
				+ lastName + "]";
	}
	
}

