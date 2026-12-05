package com.tciexp.ba.commons;

/**
 * Created by IT_NAVDEEP on 4/29/2017.
 */

public class MethodsConstants {
    public static final String METHOD_BOOKING_BASIS = "Booking_Basis";                                                  // Data_Sync_Submenu
    public static final String METHOD_GOODS_CODE = "GetGoods_Code";                                                      // Data_Sync_Submenu
    public static final String METHOD_GET_ENQUIRY_DIVISION = "GetAllDivisions_MSR";                                                      // Data_Sync_Submenu
    public static final String METHOD_GET_ALL_DOCKETS = "GetAllDocket_PickUp";                                          // Data_Sync_Submenu
    public static final String METHOD_GET_ALL_CUSTOMER = "GetAllCustomer";                                              // Data_Sync_Submenu
    public static final String METHOD_GET_ALL_CUSTOMER_TBB = "GetAllCustomer_TBB";                                      // Data_Sync_Submenu

    public static final String METHOD_PINCODE_ENQUIRY = "PinCode_Enquiry";                                              // Pick_Up_Data_Class
    public static final String METHOD_GET_GOODS_CODE = "GetGoods_Code";                                                 // Pick_Up_Data_Class
    public static final String METHOD_DOCKET_PICKUP_SUBMIT_FINAL_INVOICE = "Docket_Pickup_Submit_Final_Invoice";        // Pick_Up_Data_Class    (PICKUP SUBMIT)
    public static final String METHOD_DOCKET_ENTRY_FREIGHT_MSR = "Docket_Entry_Freight_MSR";                            // Pick_Up_Data_Class    (PICKUP SUBMIT)
    // ALTERNATE
    public static final String METHOD_DOCKET_ENTRY_FREIGHT_MSR_TBB = "Docket_Entry_Freight_MSR_TBB";                   // Pick_Up_Data_Class    (PICKUP SUBMIT)


    public static final String METHOD_VERIFY_BA_PAN_NO = "Verify_BA_Pan_No";                                            // UserRegisteration_Page
    public static final String METHOD_BA_REGISTERATION = "NewBA_Registration";                                          //  UserRegisteration_Page
    public static final String METHOD_LOGIN_USER = "Login_User";                                                        // BA_Login
    public static final String METHOD_APPROVAL_VERIFY = "Approval_Verify";                                              // MapsMainActivity

    // Scheduler - send locations every half an hour
    public static final String METHOD_BA_LOCATION = "ba_location";                                                      // BaLocationAsyncTask
    public static final String METHOD_DELIVERY_BA_TRANSACTION = "BA_TransactionData";                                   // BaLocationAsyncTask    (DELIVERY)
    // ALTERNATE
    public static final String METHOD_DELIVERY_BA_TRANSACTION_LOCATION = "BA_TransactionData_Location";                 // Delivery_Data_View_DWS    (DELIVERY  submit)
    public static final String METHOD_DELIVERY_DOCKET_DETAILS_DATA = "DocketDeleveryDetailsData";                       // Transaction_Submenu    (DELIVERY --> DC no)
    public static final String METHOD_DECODE = "Decode";                                                                // Transaction_Submenu
    public static final String METHOD_DELIVERY_DOCKET_SUMMARY = "Dwb_Summary";                                          //  Delevery_Summary_Report                    // Transaction_Submenu
                                             //  Delevery_Summary_Report                                                // Transaction_Submenu
                                           //  Delevery_Summary_Report                                                  // Transaction_Submenu

    //   ===============   EMPLOYEE   ========================//
    // (COMMON - Change Branch, Credit Policy)
    public static final String METHOD_CHECK_DELIVERY_LOGIN = "chk_dly_login";                                            // ChangeBranchDocket (Chnage New Branch)
    // Demurrage Approval
    public static final String METHOD_DEMURRAGE_CM = "Demurrage_CM";
    public static final String METHOD_DEMURRAGE_CM_SUBMIT = "Demurrage_CM_SUBMIT";
    // Change Docket Branch
    public static final String METHOD_CHECK_DELIVERY_DWB = "chk_dly_docket";                                            // ChangeBranchDocket (Chnage New Branch)
    public static final String METHOD_CHECK_DELIVERY_BRANCH = "chk_dly_brn";                                            // ChangeBranchDocket (Chnage New Branch)
    public static final String METHOD_DELIVERY_BRANCH_SUBMIT = "chk_dlybrn_submit";                                     // ChangeBranchList (Chnage New Branch/Submit)
    // CREDIT POLICY
    public static final String METHOD_CREDIT_POLICY_DETAIL = "CreditPolicy_Dtl";
    public static final String METHOD_CREDIT_POLICY_SUBMIT = "CreditPolicy_Submit";


    // Version => 1.0.1.3 Update OR 1.0.0.1
    // MSR = Minimum Sales Rate
    // API - new
    public static final String METHOD_FREIGHT_HELPER = "FreightHelp_Mobile";                                          // PickupNewActivity    (PICKUP HELPER)
    // API - NEW
    public static final String METHOD_CNOR_MOBILE_MSR_HELP = "CNOR_MOB_MSR_HELP";                                     // PickupNewActivity    (PICKUP HELPER) Basis,division
    // Api - TBB flag Added
    public static final String METHOD_GET_ALL_CUSTOMER_NAME = "GetAllCustomer_Name";                                  // Data_Sync_Submenu

    public static final String METHOD_FREIGHT_HELPER_ENQUIRY = "FreightHelp_Mobile";                                  //  PickupNewActivity (fREIGHT help)
    //~~~ Alternate webservice
    //  Version => 1.0.0.3
    public static final String METHOD_GET_ALL_CUSTOMER_NAME_MOBILE = "GetAllCustomer_Name_Mobile";                    // Data_Sync_Submenu

    // VERSION => 1.0.0.4 / 1.0.0.5 (Just version change)
    public static final String METHOD_GET_FOD_BOD = "get_fod_bod";                                                    // Inside Report
    public static final String METHOD_ALL_BOD_CUSTOMER = "GetAllBODCustomer";                                         // InputBodBranchcodeActivity
    public static final String METHOD_BA_REGISTERATION_VERSION = "NewBA_Registration_Ver";                            //  UserRegisteration_Page



    // VERSION => 1.0.0.6
    // BUG FIXES - No new webmethod

    // VERSION => 1.0.0.7
    // ALTERNATE webservice of : ~~ AppSubMenu
    public static final String METHOD_APP_SUBMENU_SDC = "AppSubMenu_SDC";                                             //  ReportMenu
    public static final String METHOD_GET_ALL_SDC_CUSTOMER = "GetAllSDCCustomer";                                     //  InputBodBranchCodeActivity

    // VERSION => 1.0.0.8
    public static final String METHOD_BELL_MSGS_ALERT = "Get_BA_Employee_Alert";                                       //  MainMenu_VBA
                                  //  MainMenu_VBA
    public static final String METHOD_GET_BA_DELIVERY_PERFORMANCE = "get_ba_dly_performance_ba";                       //  InputForBaPerformanceActivity

    // VERSION => 1.0.0.9
    //Branch XMSB customers were not showing on HELP(?) click
    // (Solution:: Customers base in XMSB is very large...webservice taking long time to respond )

    // LOGIN as 'VENDOR' feature
    // Common Methods
    public static final String METHOD_VERIFY_BA_PAN_NO_VNDR = "Verify_BA_Pan_No_Vndr";                                 // UserRegisteration_Page
    public static final String METHOD_BA_REGISTERATION_VERSION_VNDR = "NewBA_Registration_Ver_Vndr";                   //  UserRegisteration_Page
    public static final String METHOD_APPROVAL_VERIFY_VNDR = "Approval_Verify_Vndr_UserType";                                   // MainActivity
    public static final String METHOD_LOGIN_USER_VNDR = "Login_User_Vndr";                                             // BA_Login
    // Method not Common
    public static final String METHOD_DELIVERY_DOCKET_DETAILS_DATA_VNDR = "DocketDeleveryDetailsData_Vndr";            // Transaction_Submenu    (DELIVERY --> DC no)
    public static final String METHOD_DWB_SUMMARY_VNDR = "Dwb_Summary_Vndr";                                            // Delevery_Summary_Report

    // VERSION => 1.0.1.0
    // Sticker Print
    public static final String METHOD_SOFT_STICKERS = "GetSoftSeries";                                                  // Tab1    (Stcikers)
   // public static final String METHOD_DOCKET_ENTRY_PICKUP_E_STCIKER = "Docket_Entry_Submit_ESticker";                   // Pick_Up_Data_Class    (PICKUP SUBMIT)
    public static final String METHOD_PRINTING_STICKERS = "Sticker_Print_Mobile";                                     // PrintStickerListActivity

    // Version => 1.0.1.1';
    // Printing issues resolved..No new webservice.

    // Version => 1.0.1.2
    public static final String METHOD_OUTSCAN_B2H_OPTION_SHOW = "B2H_Option_Show";
    public static final String METHOD_OUTSCAN_CEHECK_LORRY_NO = "B2H_Check_Lorry_No";
    public static final String METHOD_OUTSCAN_B2H_SUBMIT = "B2H_Submit";
    public static final String METHOD_OUTSCAN_B2H_SUBMIT_SUMMARY = "B2H_Submit_Summary";
    public static final String METHOD_OUTSCAN_B2H_SUBMIT_DETAIL = "B2H_Submit_Detail";

    // Version => 1.0.1.3
    //---

    // Version => 1.0.1.4
    public static final String METHOD_OUTSCAN_B2H_REPORT_SUMMARY = "B2H_Weight_Summary";

    // Version => 1.0.1.5
    public static final String METHOD_OUTSCAN_B2H_CUST_STCIKER_REPORT = "B2H_Cust_Sticker_Detail";

    // NOTE:: Dummy method for POD check below, pls IGNORE
    public static final String METHOD_POD_UPLOAD_CHECK = "POD_UPLOAD_CHECK";
//    public static final String METHOD_PRINTING_BKG_SLIP = "";                                       // PrintBkgSlipDocketListActivity

    // Version => 1.0.1.6
    // Print Booking Receipt
//    public static final String METHOD_DOCKET_PRINT = "Docket_Print_Final";
//    public static final String METHOD_DOCKET_PRINT_HTML = "Docket_Print_Html_Cnee";

    // Special customer - Same version (1.0.1.6)
    public static final String METHOD_GET_ALL_CUSTOMERS_SCAN_BOX = "GetAllCustomer_Scan_Box";
    public static final String METHOD_STICKER_PRINT_BOX_SCAN = "Sticker_Print_Box_Scan";
    public static final String METHOD_STICKER_PRINT_BOX_SCAN_TSC = "Sticker_Print_Box_Scan_TSC";

    // E-COM  cnee call - (1.0.1.7)


    // V1.0.1.8

    public static final String METHOD_STICKER_PRINT_BOX_SCAN_LOGO = "Sticker_Print_Box_Scan_Logo";
    public static final String METHOD_STICKER_PRINT_BOX_SCAN_DWB = "Sticker_Print_Box_Scan_DWB";
    public static final String METHOD_DOCKET_PRINT_HTML = "Docket_Print_Html_Cnee";

    //    customer App - METHODS`
    /**
     * Branch_Locator
     * All_City
     * Docket_Enquiry
     * All_Country
     * All_Document
     * GetAllCity
     * FreightCalculator
     * International_frt_calculator
     *
     */

    // V1.0.1.9
    // PICKUP form change
    public static final String METHOD_DOCKET_ENTRY_OPTION_TYPE = "Docket_Entry_Option";                        // DataSyncSubmenu
//    public static final String METHOD_DOCKET_ENTRY_OPTION_TYPE = "Docket_Entry_Option_FRV";                 // DataSyncSubmenu

    public static final String METHOD_GET_ALL_DOCKETS_NEW = "GetAllDocket_PickUp_030819";
    public static final String METHOD_GET_ALL_CUSTOMERS_AUTO = "GetAllCustomer_Auto";
//    public static final String METHOD_DOCKET_ENTRY_CHARGES = "Docket_Entry_Chgs";
//    public static final String METHOD_DOCKET_ENTRY_CHARGES = "Docket_Entry_Chgs_FSC";
//    public static final String METHOD_DOCKET_ENTRY_CHARGES = "Docket_Entry_Chgs_FSC_TBB";
//    public static final String METHOD_CHECK_DOCKET_CHARGES = "Docket_Entry_Chgs_CHECK_MSR ";
//    public static final String METHOD_DOCKET_ENTRY_CHARGES = "Docket_Entry_Chgs_FSC_TBB_ECOM";
    public static final String METHOD_DOCKET_ENTRY_CHARGES = "Docket_Entry_Chgs_CHECK_MSR";


    // V1.0.2.0
    public static final String METHOD_DOCKET_ENTRY_SUBMIT_TDS = "Docket_Entry_Submit_020919__";                          // (NOT USE)
    public static final String METHOD_GET_ALL_COUNTRY_INTL = "GetAllCountry";                                           // DataSyncSubmenu
    public static final String METHOD_GET_ALL_GATEWAY_INTL = "GetAllGateway";                                          // DataSyncSubmenu
    public static final String METHOD_GET_ALL_DOCKETS_CUSTCODE = "GetAllDocket_PickUp_200919";                        // DataSyncSubmenu
    public static final String METHOD_GET_ALL_CUSTOMERS_AUTO_SUPPLIER = "GetAllCustomer_Auto_Supplier";              // DataSyncSubmenu customer
//    public static final String METHOD_DOCKET_PRINT_HTML_SUPPLIER = "Docket_Print_Html_25092019";
    public static final String METHOD_DOCKET_PRINT_HTML_SUPPLIER = "Docket_Print_Html_Main";
    public static final String METHOD_USER_REGISTERATION_COUNTER = "NewBA_Registration_Ver_Counter";
    public static final String METHOD_GET_ALL_DOCKETS_MANUAL = "GetAllDocket_PickUp_Manual";                     // DataSyncSubmenu

    // V1.0.2.1
    // Migration done to AndroidX  +  PROGUARD enabled

    // V1.0.2.??
    public static final String METHOD_MARK_BA_ATTENDANCE = "BA_Mark_Attendance_Dly_UserType";                             // BaAttendanceActivity
//    public static final String METHOD_MARK_BA_ATTENDANCE = "BA_Mark_Attendance_Verify";                                // BaAttendanceActivity new
    public static final String METHOD_LOGIN_USER_ATTENDANCE = "Login_User_Attendance";                                  // BaAttendanceActivity
//    public static final String METHOD_LOGIN_USER_ATTENDANCE_NEW = "Login_User_Pass_Validate";                        // BaAttendanceActivity
    //dev change method
    public static final String METHOD_LOGIN_USER_ATTENDANCE_NEW = "Login_User_Pass_Validate_ENCRYPT";                //BaAttendanceActivity
//    public static final String METHOD_BA_REGISTERATION_USERNAME = "NewBA_Registration_User_Name";                 // BaAttendanceActivity
    //new

    public static final String METHOD_BA_REGISTERATION_USERNAME = "NewBA_Registration_User_Name_ENCRYPT";         // BaAttendanceActivity
    public static final String METHOD_IS_VALID_PICKUP_CUSTOMER = "Customerwise_Detail";                          // PickupProposedActivity
    // V1.0.2.3
    public static final String METHOD_SYNC_DWB_STICKER = "Sync_Docket_Sticker";                                // PickupProposedActivity
    // V1.0.2.4
    public static final String METHOD_PICKUP_REQ_PENDING = "PICKUP_REQ_PENDING";                             // PickupProposedActivity
    // V1.0.2.5
    // Android 10 updated
    // V1.0.2.6
    public static final String METHOD_GET_ALL_PINCODES = "Get_All_Pincode"; //(NOT USE)                              // PickupProposedActivity
    public static final String METHOD_DOCKET_ENTRY_AUTO_27 = "Docket_Entry_Submit_Auto_270120__";  //(NOT USE)      // PickupProposedActivity
    public static final String METHOD_PINCODE_ENQUIRY_BKG = "PinCode_Enquiry_Bkg";                                 // Pick_Up_Data_Class
    // V1.0.2.7
    public static final String METHOD_GET_ALL_PACKINGS = "GetAllPackingType";                                    // Pick_Up_Data_Class
           // Pick_Up_Data_Class


   //////////////////////////////// Arun ////////////////////////////////
//    public static final String METHOD_Change_Password_BA = "Change_Password_BA";                              // Change BA Password
    public static final String METHOD_Change_Password_BA = "Change_Password_BA_ENCRYPT";                       // Change BA Password
    public static final String METHOD_DOCKET_ENTRY_SUBMIT = "Docket_Entry_Submit_290619";                     // PickupNewActivity Submit
    public static final String METHOD_BELL_BA_Alert_Html = "BA_Alert_Html";                                  // get alert message main page
    public static final String METHOD_DAMAGE_DOCKET_INFO = "Damage_Info";                                   // Damage_Info Damage docket entry
    public static final String METHOD_DAMAGE_DOCKET_INFO_SUBMIT = "Damage_Info_Submit";                    // Damage_Info Damage docket entry Submit
    public static final String METHOD_Circular_Path = "Circular_Path";                                    // Circular Path

    public static final String METHOD_GSTIN_Check = "GSTIN_Check";
//    public static final String METHOD_ALL_DIV = "GetAllDivisions";                                        // get all Division  Data_Sync_Submenu
    public static final String METHOD_ALL_DIV = "GetAllDivisions_ECOM";                                    // get all Division  Data_Sync_Submenu
     public static final String METHOD_STICKER_ENQUIRY_HTML = "Sticker_Enquiry_Html";
     public static final String METHOD_ADD_STICKER = "Add_Sticker";                                         //add sticker
     public static final String METHOD_PRINTING_STICKERS_VERTICAL = "Sticker_Print_Mobile_`Vertical";
    public static final String METHOD_RESEND_OTP_FOR_DELIVERY = "Resend_OTP_Customer";                             //delivery time resend otp
    public static final String METHOD_DECODE_UNDLYPHOTO = "Decode_UndlyPhoto";                                    // undelivery or dly message and photo capture flag
//    public static final String METHOD_DOCKET_DELIVERY_CNEE_CALL = "DocketDelivery_Cnee_Call";                  //DC no get
    public static final String METHOD_DOCKET_DELIVERY_CNEE_CALL = "DocketDelivery_Cnee_Call_NEW";               // DC no get
    public static final String METHOD_Customer_Location_Save = "Customer_Location_Save_UserType";              // Save customer Location
    // V1.0.3.7
    public static final String METHOD_GetAllCustomers_GodownBkg = "GetAllCustomers_GodownBkg";                //GetAllCustomers_GodownBkg(Sync time)
      public static final String METHOD_Cnor_Mobile_Verify = "Cnor_Mobile_Verify";                           //get opt for counter booking
    public static final String METHOD_GetCustomerForLocation = "GetAllCustomerForLocation";                 // get customer for location
      public static final String METHOD_OTPVerify_UserType = "OTP_Verify_UserType";                        //otp after login
    // V1.0.3.8
    public static final String METHOD_DLY_Feedback_Customer = "DLY_Feedback_Customer";                     //DLY  Customer Feedback
    public static final String METHOD_BELL_BA_Guidelines = "BA_Guidelines";                               // get alert message main page
    public static final String METHOD_GetVendorLocation = "GetVendorLocation";                           // get vendor vehicle location
    // V1.0.3.10
    public static final String METHOD_Add_Sticker_Dim = "Add_Sticker_Dim";                                   // get and submit add sticker with cft
    // V1.0.3.12
    public static final String METHOD_Cash_ChequeDeposit = "Cash_ChequeDeposit";                               // submit Cash Cheque Deposit
    public static final String METHOD_GetRemainingStickerCount = "GetRemainingStickerCount";                  // Get Remaining Sticker Count
    public static final String METHOD_GetVehicleDetail = "GetVehicleDetail";                                 // Get pickup vehicle no

//    public static final String METHOD_Docket_Entry_Submit_CFT_With_Vehicle = "Docket_Entry_Submit_CFT_With_Vehicle";           // pickup entry submit (PickupProposedActivity)
//    public static final String METHOD_Docket_Entry_Submit_CFT_With_Vehicle = "Docket_Entry_Submit_CFT_With_Vehicle_New";      // pickup entry submit (PickupProposedActivity)
//    public static final String METHOD_Docket_Entry_Submit_CFT_With_Vehicle = "Docket_Entry_Submit_CFT_With_Vehicle_ECOM";    // pickup entry submit (PickupProposedActivity)
//    public static final String METHOD_Docket_Entry_Submit_CFT_With_Vehicle = "Docket_Entry_Submit";                         // pickup entry submit (PickupProposedActivity)
    public static final String METHOD_Docket_Entry_Submit_CFT_With_Vehicle = "Docket_Entry_Submit_Sundry";                   // pickup entry submit (PickupProposedActivity)
    //V1.0.4.0
    public static final String METHOD_GetUPIPaymentEnquiry = "GetUPIPaymentEnquiry";                              // Get UPI Payment Enquiry
    public static final String METHOD_BA_Deposit_Verify = "BA_Deposit_Verify";                                   // Ba cash, cheque deposit verification
    public static final String METHOD_DWB_Discount = "DWB_Discount";                                            // Get and apply fuel surcharge discount
    public static final String METHOD_GetDFSCDiscoutDetail = "GetDFSCDiscoutDetail";                           // Get DFSC Discout Detail fuel surcharge discount List
    public static final String METHOD_AllowAccessGalaryimg = "AllowAccessGalaryimg";                          // Allow Access Gallery img
    //V1.0.4.1 dev
//    public static final String METHOD_DELIVERY_BA_DLY_UNDLY_PHOTO_SUBMIT_IdProof = "BA_Dly_UnDly_Photo_Submit_IdProof";           // Delivery Submit "";
//    public static final String METHOD_DELIVERY_BA_DLY_UNDLY_PHOTO_SUBMIT_IdProof = "BA_Dly_UnDly_Submit";                        // Delivery Submit "";
    public static final String METHOD_DELIVERY_BA_DLY_UNDLY_PHOTO_SUBMIT_IdProof = "BA_DC_CLOSE_SUBMIT";                          // Delivery Submit "";
    public static final String METHOD_GetStickerSize = "GetStickerSize";                                                         // sticker size 3*2,3*3,3*4 "";
    public static final String METHOD_Sticker_Print_Mobile_Vertical_print_Type = "Sticker_Print_Mobile_Vertical_print_Type";
    //V1.0.4.8 BA_Business
    public static final String METHOD_New_Customer_Reference = "New_Customer_Reference";
    public static final String METHOD_BA_Business = "BA_Business";
    public static final String METHOD_PINCODE_GOODS_DESC = "Booking_Goods_Code";
    //    public static final String METHOD_GetVehicleDetail = "GetVehicleDetail_FRV";
    // Added in Report Menu - MSR Enquiry
    public static final String METHOD_FREIGHT_HELP_BA = "FreightHelp_Mobile_BA";
    public static final String METHOD_FREIGHT_HELP_BA_DIV = "FreightHelp_Mobile_BA_Div_MBG";
    public static final String METHOD_DWB_APPOINTMENT = "DWB_DLY_CHECK";
    public static final String METHOD_SAVE_TOKEN_NUM = "DWB_DLY_CHECK_TOKEN ";
    public static final String METHOD_BOOKING_ID = "GetAllOrder_PickUp_MBG ";
    public static final String METHOD_BOOKING_DETAIL = "GetOrderDTL_PickUp_MBG ";
    public static final String METHOD_SUBMIT_MBG_DWB = "Docket_Entry_Submit_Online_MBG ";
    public static final String METHOD_PENDING_STICKER = "Sticker_Print_Box_Scan_Summary ";
    public static final String METHOD_PENDING_BOX_DETAIL = "Sticker_Print_Box_Scan_detail ";
    public static final String METHOD_MULTI_EWAY_BILL_DATA = "MultiEwayBillForSingleDwb";
//    public static final String METHOD_CHECK_DOCKET_CHARGES = "Docket_Entry_Chgs_CHECK";
    public static final String METHOD_CHECK_DOCKET_CHARGES = "Docket_Entry_Chgs_CHECK_Sundry";
    public static final String METHOD_VERIFY_CUSTOMER_UPI = "UPI_Payment_Verify" ;
    public static final String METHOD_SUNDRY_CALCULATOR = "Sundry_Freight_Calculater";
    public static final String METHOD_Freight = "Docket_MSR_FREIGHT" ;
    public static final String METHOD_ECOM_BARCODE_BOOKING = "ecom_Scaner_DWB" ;
    public static final String METHOD_AUTO_MAPPING_BRANCH = "GetAllDivisions" ;
    public static final String METHOD_GET_PICKUP_REF = "GetPICKUP_REF" ;
    public static final String METHOD_GET_PICKUP_REF_DETAIL = "GetPICKUP_REF_DETAIL" ;

}