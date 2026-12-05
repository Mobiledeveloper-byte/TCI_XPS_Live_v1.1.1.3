package com.tciexp.ba.entity;

import android.graphics.Bitmap;

public class BA_Entity 
{
	private int ba_id;
	
	private String dwb_no;
	private String tot_pkgs;
	private String weight;
	private String basis;
	private String tot_frt;
	private String exception_code;
	private String remarks;
	private String dly_status;
	private String short_pkt;
	private String damage_amt;
	private String dlvd_to;
	private String mobile_no;
	private String tot_cod_collect;
	private String tot_pod_colect;
	private String cod_amt;
	private String fod_amt;
	private String recv_amt;
	private String pILFERAGE_AMT;
	private String bmp;
	private String file_name;
	private String brn;


	
	public BA_Entity(int i, final String dwb_no,final String tot_pkgs,
			final String weight,final String basis,
			final String tot_frt,final String exception_code,
			final String remarks,final String dly_status,
			final String damage_amt,final String short_pkt,
			final String dlvd_to,final String mobile_no,
			final String tot_cod_collect,final String tot_pod_colect,
			final String cod_amt,final String fod_amt,
			final String recv_amt,final String pILFERAGE_AMT,final String encImage,
			final String file_name, final String brn) 
	{
		this.ba_id=1;
		this.dwb_no = dwb_no;
		this.tot_pkgs = tot_pkgs;
		this.weight = weight;
		this.basis = basis;
		this.tot_frt = tot_frt;
		this.exception_code = exception_code;
		this.remarks = remarks;
		this.dly_status = dly_status;
		this.short_pkt = damage_amt;
		this.damage_amt = damage_amt;
		this.dlvd_to = dlvd_to;
		this.mobile_no = mobile_no;
		this.tot_cod_collect = tot_cod_collect;
		this.tot_pod_colect = tot_pod_colect;
		this.cod_amt = cod_amt;
		this.fod_amt = fod_amt;
		this.recv_amt = recv_amt;
		this.pILFERAGE_AMT = pILFERAGE_AMT;
		this.bmp=encImage;
		this.file_name = file_name;
		this.brn = brn;
	}

//	public void BA_Entity1(int i, final String dwb_no,final String tot_pkgs,final String weight,
//			final String basis,final String tot_frt,final String exception_code,final String remarks,
//			final String dly_status,final String short_pkt,final String damage_amt,final String dlvd_to,
//			final String mobile_no,final String tot_cod_collect,final String tot_pod_colect,final String cod_amt,
//			final String fod_amt,final String recv_amt,final String pILFERAGE_AMT,Bitmap b,final String file_name,final String brn) 
//	      {
//		
//		
//		ba_id = i;
//		
//		this.dwb_no = dwb_no;
//		this.tot_pkgs = tot_pkgs;
//		this.weight = weight;
//		this.basis = basis;
//		this.tot_frt = tot_frt;
//		this.exception_code = exception_code;
//		this.remarks = remarks;
//		this.dly_status = dly_status;
//		this.short_pkt = short_pkt;
//		this.damage_amt = damage_amt;
//		this.dlvd_to = dlvd_to;
//		this.mobile_no = mobile_no;
//		this.tot_cod_collect = tot_cod_collect;
//		this.tot_pod_colect = tot_pod_colect;
//		this.cod_amt = cod_amt;
//		this.fod_amt = fod_amt;
//		this.recv_amt = recv_amt;
//		this.pILFERAGE_AMT = pILFERAGE_AMT;
//		this.bmp = b;
//		this.file_name = file_name;
//		this.brn = brn;
//		
//		
//	}
//	
	
	

	

	public BA_Entity(Bitmap photo) {
		// TODO Auto-generated constructor stub
	}

	public int getId() 
	{
		return ba_id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(int id) 
	{
		this.ba_id = id;
	}
	public String getBitmap() 
	{
		return bmp;
	}
	public void setBitmap(String bm) 
	{
		this.bmp = bm;
	}
	/**
	 * @return the firstName
	 */
	public String getDwb_no() 
	{
		return dwb_no;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setDwb_no(String dwb_no) 
	{
		this.dwb_no = dwb_no;
	}

	public String gettot_pkgs() 
	{
		return tot_pkgs;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void settot_pkgs(String tot_pkgs) 
	{
		this.tot_pkgs = tot_pkgs;
	}
	
	public String getweight() 
	{
		return weight;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setweight(String weight) 
	{
		this.weight = weight;
	}
	
	public String getbasis() 
	{
		return basis;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setbasis(String basis) 
	{
		this.basis = basis;
	}
	
	public String gettot_frt() 
	{
		return tot_frt;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void settot_frt(String tot_frt) 
	{
		this.tot_frt = tot_frt;
	}
	
	
	public String getexception_code() 
	{
		return exception_code;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setexception_code(String exception_code) 
	{
		this.exception_code = exception_code;
	}
	public String getremarks() 
	{
		return remarks;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setremarks(String remarks) 
	{
		this.remarks = remarks;
	}
	
	public String getdly_status() 
	{
		return dly_status;
	}

	public void setdly_status(String dly_status) 
	{
		this.dly_status = dly_status;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public String getshort_pkt() 
	{
		return short_pkt;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setshort_pkt(String short_pkt) 
	{
		this.short_pkt = short_pkt;
	}
	public String getdamage_amt() 
	{
		return damage_amt;
	}

	public void setdamage_amt(String damage_amt) 
	{
		this.damage_amt = damage_amt;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public String getdlvd_to() 
	{
		return dlvd_to;
	}

	public void setdlvd_to(String dlvd_to) 
	{
		this.dlvd_to = dlvd_to;
	}
	
	public String getmobile_no() 
	{
		return mobile_no;
	}

	public void setmobile_no(String mobile_no) 
	{
		this.mobile_no = mobile_no;
	}
	
	
	public String gettot_cod_collect() 
	{
		return tot_cod_collect;
	}

	public void settot_cod_collect(String tot_cod_collect) 
	{
		this.tot_cod_collect = tot_cod_collect;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public String gettot_pod_colect() 
	{
		return tot_pod_colect;
	}

	public void settot_pod_colect(String tot_pod_colect) 
	{
		this.tot_pod_colect = tot_pod_colect;
	}
	
	
	public String getcod_amt() 
	{
		return cod_amt;
	}

	public void setcod_amt(String cod_amt) 
	{
		this.cod_amt = cod_amt;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public String getfod_amt() 
	{
		return fod_amt;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setfod_amt(String fod_amt) 
	{
		this.fod_amt = fod_amt;
	}
	
	public String getrecv_amt() 
	{
		return recv_amt;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setrecv_amt(String recv_amt) 
	{
		this.recv_amt = recv_amt;
	}
	public String getpILFERAGE_AMT() 
	{
		return pILFERAGE_AMT;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setpILFERAGE_AMT(String pILFERAGE_AMT) 
	{
		this.pILFERAGE_AMT = pILFERAGE_AMT;
	}
	
	
	public String getfile_name() 
	{
		return file_name;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setfile_name(String file_name) 
	{
		this.file_name = file_name;
	}
	
	
	public String getbrn() 
	{
		return brn;
	}

	/**
	 * @param firstName the firstName to set
	 */
	public void setbrn(String brn) 
	{
		this.brn = brn;
	}
	@Override
	public String toString() 
	{
		return "BA_Entity[id=" + ba_id + ", dwb_no=" + dwb_no + ", tot_pkgs="
				+ tot_pkgs + ", weight="+ weight +
				", basis="+ basis + ", tot_frt="+ tot_frt + ", exception_code="+ exception_code +
				", remarks="+ remarks +", dly_status="+ dly_status +
				", short_pkt="+ short_pkt +
				", damage_amt="+ damage_amt +", dlvd_to="+ dlvd_to +
				", mobile_no="+ mobile_no +", tot_cod_collect="+ tot_cod_collect +", tot_pod_colect="+ tot_pod_colect +", cod_amt="+ cod_amt +", " +
						"fod_amt="+ fod_amt +", recv_amt="+ recv_amt +", pILFERAGE_AMT="+ pILFERAGE_AMT +", bmp="+ bmp +"" +
								", file_name="+ file_name +", brn="+ brn +"]";
	}
}
