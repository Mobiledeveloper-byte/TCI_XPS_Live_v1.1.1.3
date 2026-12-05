package com.tciexp.ba.db;

public class Contact {
	
	//private variables
	int _id;
	String _divcode;
	String _dwbnumber;
	
	// Empty constructor
	public Contact(){
		
	}
	// constructor
	public Contact(int id, String divname, String _dwbnumber){
		this._id = id;
		this._divcode = divname;
		this._dwbnumber = _dwbnumber;
	}
	
	// constructor
	public Contact(String divname, String _dwbnumber){
		this._divcode = divname;
		this._dwbnumber = _dwbnumber;
	}
	// getting ID
	public int getId(){
		return this._id;
	}
	
	// setting id
	public void setID(int id){
		this._id = id;
	}
	
	// getting name
	public String getName(){
		return this._divcode;
	}
	
	// setting name
	public void setName(String name){
		this._divcode = name;
	}
	
	// getting phone number
	public String getPhoneNumber(){
		return this._dwbnumber;
	}
	
	// setting phone number
	public void setPhoneNumber(String dwbnumber){
		this._dwbnumber = dwbnumber;
	}
	@Override
	public String toString() 
	{
		return "Contact[id=" + _id + ", _divcode=" + _divcode + ", _dwbnumber="+ _dwbnumber +"]";
	}
}
