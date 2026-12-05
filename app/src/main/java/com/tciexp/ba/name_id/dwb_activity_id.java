package com.tciexp.ba.name_id;

import java.util.List;

import com.tciexp.ba.db.Contact;

public interface dwb_activity_id 
{
    public void addDWB(Contact cnt);
	
	
	public Contact getDWB(int id);
	
	public List<Contact> getAllDWB();

	/**
	 * Getting NameVO Count
	 * @return
	 */
	public int getDWB();

	/**
	 * Updating single NameVO
	 * @param name
	 * @return
	 */
	public int updateDWB(Contact cnt);

	/**
	 * Deleting single NameVO
	 * @param name
	 */
	public void deleteDWB(Contact cnt);
	
	/**
	 * Deleting all NameVOs
	 */
	public void deleteDWB();
}
