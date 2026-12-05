package com.tciexp.ba.tab.pager;

import java.util.List;



/**
 * @author Prabu
 *
 */
public interface Cust_Reference_Class 
{

	/**
	 *  Adding new NameVO
	 * @param name
	 */
	public void addCustCode(Cust_Code_ID custcode);
 
	/**
	 * Getting single NameVO
	 * @param id
	 * @return
	 */
	public NameVO getCustCode(int id);

	/**
	 * Getting All NameVO
	 * @return
	 */
	public List<Cust_Code_ID> getAllCustCode();

	/**
	 * Getting NameVO Count
	 * @return
	 */
	public int getCustCodeCount();

	/**
	 * Updating single NameVO
	 * @param name
	 * @return
	 */
	public int updateCustCode(Cust_Code_ID custcode);

	/**
	 * Deleting single NameVO
	 * @param name
	 */
	public void deleteCustCode(Cust_Code_ID custcode);
	
	/**
	 * Deleting all NameVOs
	 */
	public void deleteAllCustCode();
	
}
