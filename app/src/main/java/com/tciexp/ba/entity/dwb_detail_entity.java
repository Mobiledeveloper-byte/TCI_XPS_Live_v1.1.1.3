package com.tciexp.ba.entity;

public class dwb_detail_entity 
{
	private int id_dwb;
	private String DC_NO1,DWB_NO1,MR_NO1,MR_DT1,
	MR_AMOUNT1,COMM_AMT1,DWB_BOOKING_BASIS1,
	ACTUAL_WEIGHT1,CHARGED_WEIGHT1,
	TOT_PKGS1,TOT_FREIGHT1,COD_YN1,COD_AMT1;
	
	
	/**
	 * Default constructor
	 */
	public dwb_detail_entity()
	{
		this.id_dwb=1;
		this.DC_NO1="DC_NO1";
		this.DWB_NO1="DWB_NO1";
		this.MR_NO1="MR_NO1";
		this.MR_DT1="MR_DT1";
		this.MR_AMOUNT1="MR_AMOUNT1";
		this.COMM_AMT1="COMM_AMT1";
		this.DWB_BOOKING_BASIS1="DWB_BOOKING_BASIS1";
		this.ACTUAL_WEIGHT1="ACTUAL_WEIGHT1";
		this.CHARGED_WEIGHT1="CHARGED_WEIGHT1";
		this.TOT_PKGS1="TOT_PKGS1";
		this.TOT_FREIGHT1="TOT_FREIGHT1";
		this.COD_YN1="COD_YN1";
		this.COD_AMT1="COD_AMT1";
	}
	
	/** 
	 * Parameterized constructor
	 * @param id
	 * @param firstName
	 * @param lastName
	 */
	public dwb_detail_entity(final int id,final String DC_NO1,
			final String DWB_NO1,
			final String MR_NO1,
			final String MR_DT1,
			final String MR_AMOUNT1,
			final String COMM_AMT1,
			final String DWB_BOOKING_BASIS1,
			final String ACTUAL_WEIGHT1,
			final String CHARGED_WEIGHT1,
			final String TOT_PKGS1,
			final String TOT_FREIGHT1,
			final String COD_YN1,
			final String COD_AMT1)
	{
		this.id_dwb=id;
		this.DC_NO1=DC_NO1;
		this.DWB_NO1=DWB_NO1;
		this.MR_NO1=MR_NO1;
		this.MR_DT1=MR_DT1;
		this.MR_AMOUNT1=MR_AMOUNT1;
		this.COMM_AMT1=COMM_AMT1;
		this.DWB_BOOKING_BASIS1=DWB_BOOKING_BASIS1;
		this.ACTUAL_WEIGHT1=ACTUAL_WEIGHT1;
		this.CHARGED_WEIGHT1=CHARGED_WEIGHT1;
		this.TOT_PKGS1=TOT_PKGS1;
		this.TOT_FREIGHT1=TOT_FREIGHT1;
		this.COD_YN1=COD_YN1;
		this.COD_AMT1=COD_AMT1;
	}

	/**
	 * @return the id
	 */
	public int getId() 
	{
		return id_dwb;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(int id) 
	{
		this.id_dwb = id;
	}

	/**
	 * @return the firstName
	 */
	public String getDC_NO1() 
	{
		return DC_NO1;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setDC_NO1(String DC_NO1) 
	{
		this.DC_NO1 = DC_NO1;
	}
	
	public String getDWB_NO1() 
	{
		return DWB_NO1;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setDWB_NO1(String DWB_NO1) 
	{
		this.DWB_NO1 = DWB_NO1;
	}


	public String getMR_NO1() 
	{
		return MR_NO1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setMR_NO1(String MR_NO1) 
	{
		this.MR_NO1 = MR_NO1;
	}

	/////
	
	public String getMR_DT1() 
	{
		return MR_DT1;
	}


//	,
//	,,

	public void setMR_DT1(String MR_DT1) 
	{
		this.MR_DT1 = MR_DT1;
	}
	///
	public String getMR_AMOUNT1() 
	{
		return MR_AMOUNT1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setMR_AMOUNT1(String MR_AMOUNT1) 
	{
		this.MR_AMOUNT1 = MR_AMOUNT1;
	}
	///
	public String getCOMM_AMT1() 
	{
		return COMM_AMT1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setCOMM_AMT1(String COMM_AMT1) 
	{
		this.COMM_AMT1 = COMM_AMT1;
	}
	///
	public String getDWB_BOOKING_BASIS1() 
	{
		return DWB_BOOKING_BASIS1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setDWB_BOOKING_BASIS1(String DWB_BOOKING_BASIS1) 
	{
		this.DWB_BOOKING_BASIS1 = DWB_BOOKING_BASIS1;
	}
	///
	public String getACTUAL_WEIGHT1() 
	{
		return ACTUAL_WEIGHT1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setACTUAL_WEIGHT1(String ACTUAL_WEIGHT1) 
	{
		this.ACTUAL_WEIGHT1 = ACTUAL_WEIGHT1;
	}
	//
	public String getCHARGED_WEIGHT1() 
	{
		return CHARGED_WEIGHT1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setCHARGED_WEIGHT1(String CHARGED_WEIGHT1) 
	{
		this.CHARGED_WEIGHT1 = CHARGED_WEIGHT1;
	}
	////	,,,;
	public String getTOT_PKGS1() 
	{
		return TOT_PKGS1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setTOT_PKGS1(String TOT_PKGS1) 
	{
		this.TOT_PKGS1 = TOT_PKGS1;
	}
	//
	public String getTOT_FREIGHT1() 
	{
		return TOT_FREIGHT1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setTOT_FREIGHT1(String TOT_FREIGHT1) 
	{
		this.TOT_FREIGHT1 = TOT_FREIGHT1;
	}
	///
	public String getCOD_YN1() 
	{
		return COD_YN1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setCOD_YN1(String COD_YN1) 
	{
		this.COD_YN1 = COD_YN1;
	}
	//
	public String getCOD_AMT1() 
	{
		return COD_AMT1;
	}

	/**
	 * @param lastName the lastName to set
	 */
	public void setCOD_AMT1(String COD_AMT1) 
	{
		this.COD_AMT1 = COD_AMT1;
	}
	//
//	private String DWB_NO1,MR_NO1,MR_DT1,
//	MR_AMOUNT1,COMM_AMT1,DWB_BOOKING_BASIS1,
//	ACTUAL_WEIGHT1,CHARGED_WEIGHT1,
//	TOT_PKGS1,TOT_FREIGHT1,COD_YN1,COD_AMT1;
	/// ", lastName="+ lastName +
	@Override
	public String toString() 
	{
		return "dwb_detail_entity [id=" + id_dwb + ",+ DC_NO1="+ DC_NO1 + ", DWB_NO1=" + DWB_NO1 
				+ ", MR_NO1="+ MR_NO1 +
				", MR_DT1="+ MR_DT1 + ", MR_AMOUNT1="+ MR_AMOUNT1 + ", COMM_AMT1="+ COMM_AMT1 +
				", DWB_BOOKING_BASIS1="+ DWB_BOOKING_BASIS1 +", ACTUAL_WEIGHT1="+ ACTUAL_WEIGHT1 +
				", CHARGED_WEIGHT1="+ CHARGED_WEIGHT1 +
				", TOT_PKGS1="+ TOT_PKGS1 +", TOT_FREIGHT1="+ TOT_FREIGHT1 +
				", COD_YN1="+ COD_YN1 +", COD_AMT1="+ COD_AMT1 +"]";
	}
	
}

