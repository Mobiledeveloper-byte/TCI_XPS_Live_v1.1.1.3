package com.tciexp.ba.name_id;

import java.util.List;

import com.tciexp.ba.entity.dc_dwb_Class;



/**
 * @author Prabu
 *
 */
public interface dcdwb_class_activity1 
{

	/**
	 *  Adding new NameVO
	 * @param name
	 */
	public void addNameVO(dc_dwb_Class name);
 
	/**
	 * Getting single NameVO
	 * @param id
	 * @return
	 */
	public dc_dwb_Class getNameVO(int id);

	/**
	 * Getting All NameVO
	 * @return
	 */
	public List<dc_dwb_Class> getAllNameVO();

	/**
	 * Getting NameVO Count
	 * @return
	 */
	public int getNameVOCount();

	/**
	 * Updating single NameVO
	 * @param name
	 * @return
	 */
	public int updateNameVO(dc_dwb_Class name);

	/**
	 * Deleting single NameVO
	 * @param name
	 */
	public void deleteNameVO(dc_dwb_Class name);
	
	/**
	 * Deleting all NameVOs
	 */
	public void deleteAllNames();
	
}
