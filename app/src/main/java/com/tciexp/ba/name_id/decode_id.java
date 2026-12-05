package com.tciexp.ba.name_id;

import java.util.List;

import com.tciexp.ba.entity.Decode_Activity;



/**
 * @author Prabu
 *
 */
public interface decode_id 
{

	/**
	 *  Adding new NameVO
	 * @param name
	 */
	public void addNameVO(Decode_Activity name);
 
	
	/**
	 * Getting single NameVO
	 * @param id
	 * @return
	 */
	public Decode_Activity getNameVO(int id);

	/**
	 * Getting All NameVO
	 * @return
	 */
	public List<Decode_Activity> getAllNameVO();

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
	public int updateNameVO(Decode_Activity name);

	/**
	 * Deleting single NameVO
	 * @param name
	 */
	public void deleteNameVO(Decode_Activity name);
	
	/**
	 * Deleting all NameVOs
	 */
	public void deleteAllNames();
	
}
