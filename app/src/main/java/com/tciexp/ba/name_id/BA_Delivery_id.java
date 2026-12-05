package com.tciexp.ba.name_id;

import java.util.List;

import com.tciexp.ba.entity.BA_Entity;

public interface BA_Delivery_id 
{
  public void addbadetail(BA_Entity add);
  
  public BA_Entity getaddbadetail(int id);
  
  public List<BA_Entity> getAlladdbadetail();
  
  public int getaddbadetailVOCount();
  
  public int updateNameVO(BA_Entity add);

	/**
	 * Deleting single NameVO
	 * @param name
	 */
	public void deleteaddbadetail(BA_Entity add);
	
	/**
	 * Deleting all NameVOs
	 */
	public void deleteaddbadetail();
}
