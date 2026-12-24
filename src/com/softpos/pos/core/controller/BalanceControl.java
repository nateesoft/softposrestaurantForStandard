package com.softpos.pos.core.controller;

import com.softpos.util.ThaiUtil;
import com.softpos.pos.core.model.POSConfigSetup;
import com.softpos.constants.PublicVar;
import com.softpos.pos.core.model.BalanceBean;
import com.softpos.pos.core.model.MemberBean;
import com.softpos.pos.core.model.ProductBean;
import com.softpos.pos.core.model.RabbitMQOrderBean;
import com.softpos.pos.core.model.RabbitMQOrderBean.ItemDetail;
import com.softpos.connection.database.MySQLConnect;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.softpos.util.AppLogUtil;
import com.softpos.util.DateUtil;

public class BalanceControl {

    private BalanceBean balanceCurrent = new BalanceBean();
    private final MySQLConnect mysqlConnect;
    private final POSConfigSetup POSConfigSetup;
    private final DateUtil dateUtil = new DateUtil();

    public BalanceControl() {
        this.mysqlConnect = new MySQLConnect();
        this.POSConfigSetup = new POSConfigSetup();
    }

    BalanceControl(MySQLConnect mysqlConnect) {
        this.mysqlConnect = mysqlConnect;
        this.POSConfigSetup = new POSConfigSetup();
    }

    public String getLastIndex(String tableNo) {
        String tempIndex = "";
        try {
            mysqlConnect.open(this.getClass());
            String sql = "select max(R_Index) R_Index from balance "
                    + "where r_table='" + tableNo + "';";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                if (rs.next()) {
                    tempIndex = rs.getString("R_Index");
                } else {
                    tempIndex = "";
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return tempIndex;
    }

    public boolean saveBalance(BalanceBean bb) {
        BalanceBean bean = new BalanceBean();

        //### Save to balance ###
        bean.setR_ETD(bb.getR_ETD());//set default E
        bean.setR_Table(bb.getR_Table());
        bean.setR_Emp(bb.getR_Emp());
        bean.setR_PluCode(bb.getR_PluCode());
        bean.setR_Quan(bb.getR_Quan());
        bean.setR_PrQuan(0);
        bean.setMacno(PublicVar.MACNO);

        bean.setR_KicPrint(bb.getR_KicPrint());
        bean.setR_Pause(bb.getR_Pause());

        /*สำหรับคำนวณโปรโมชัน*/
        bean.setR_PrType("");//set default ''
        bean.setR_PrCode("");//set default ''
        bean.setR_PrDisc(0);
        bean.setR_PrBath(0);
        bean.setR_PrAmt(0);
        bean.setR_PrCuType("");//set default ''
        bean.setR_PrCuCode("");
        bean.setR_PrChkType("");

        // สำหรับส่วนลดสมาชิก            
        bean.setR_PrSubType(bb.getR_PrSubType());
        bean.setR_PrSubCode(bb.getR_PrSubCode());
        bean.setR_PrSubQuan(bb.getR_PrSubQuan());
        bean.setR_PrSubDisc(bb.getR_PrSubDisc());
        bean.setR_PrSubBath(bb.getR_PrSubBath());
        bean.setR_PrSubAmt(bb.getR_PrSubAmt());
        bean.setR_QuanCanDisc(bb.getR_QuanCanDisc());

        bean.setR_Void("");
        bean.setR_Serve("");
        bean.setR_PrintOK("Y");
        bean.setPosStk("0");
        bean.setR_Order("1");
        bean.setR_MemSum("N");
        bean.setR_MoveItem("N");
        bean.setR_MovePrint("N");
        //bill.setR_CardPay("N");
        bean.setR_Pickup("P");
        bean.setR_KicOK("");

        bean.setR_CallWait("");
        bean.setR_VoidPause("");

        bean.setR_Opt1(bb.getR_Opt1());
        bean.setR_Opt2(bb.getR_Opt2());
        bean.setR_Opt3(bb.getR_Opt3());
        bean.setR_Opt4(bb.getR_Opt4());
        bean.setR_Opt5(bb.getR_Opt5());
        bean.setR_Opt6(bb.getR_Opt6());
        bean.setR_Opt7(bb.getR_Opt7());
        bean.setR_Opt8(bb.getR_Opt8());
        bean.setR_Opt9(bb.getR_Opt9());

        bean.setVoidMSG(bb.getVoidMSG());

        bean.setR_MoveFrom("");
        bean.setR_MoveUser("");

        bean.setCashier(bb.getCashier());

        bean.setR_Status("Y");
        bean.setR_Void("");
        bean.setR_VoidUser("");
        bean.setR_VoidTime("");
        bean.setR_MoveFlag("0");

        ProductControl productControl = AppContext.getProductControl();
        ProductBean product = productControl.getProductByPCode(bb.getR_PluCode());

        bean.setR_Index(bb.getR_Index());//หมายเลขโต๊ะ/ลำดับที่รายการอาหาร
        bean.setR_Table(bb.getR_Table());//หมายเลขโต๊ะ
        bean.setCashier(bb.getCashier());//รหัส login
        bean.setR_Emp(bb.getR_Emp());//รหัสบริกร
        bean.setR_PluCode(product.getPCode());//รหัสสินค้า
        bean.setR_PName(product.getPDesc());//ชื่อสินค้า
        bean.setR_PEName(product.getPEDesc());//ชื่อสินค้าENG
        bean.setR_Unit(ThaiUtil.Unicode2ASCII(product.getPUnit1()));//หน่วยนับ
        bean.setR_Group(product.getPGroup());//กลุ่มสินค้า
        bean.setR_Status(product.getPStatus());//การคิดราคาขาย (P=อัตโนมัติ(Plu), D=กำหนดเองตามป้าย(SDP), T=คำนวณตามเวลา(Time))
        bean.setR_Normal(product.getPNormal());//สถานะสินค้า (N=Normal, C=Consign, S=Special)
        bean.setR_Discount(product.getPDiscount());//สามารถให้ส่วนลดได้
        bean.setR_Service(product.getPService());//คิดค่าบริการ
        bean.setR_Stock(product.getPStock());//จัดทำสต็อกหรือไม่
        bean.setR_Set(product.getPSet());//เป็นสินค้าชุดหรือไม่
        bean.setR_Vat(product.getPVat());//คิดภาษีหรือไม่
        bean.setR_Type(product.getPType());//ประเภทสินค้า
        bean.setR_Quan(bb.getR_Quan());//จำนวนที่สั่ง
        bean.setR_Price(bb.getR_Price());//ราคาสินค้า
        bean.setR_Total(bb.getR_Quan() * bb.getR_Price());//ราคารวม            
        bean.setR_Kic(product.getPKic());

        bean.setStkCode(bb.getStkCode());
        bean.setPosStk(product.getPOSStk());

        bean.setR_LinkIndex(bb.getR_LinkIndex());
        if (bb.getR_LinkIndex() == null) {
            bean.setR_LinkIndex("");
        } else {
            bean.setR_LinkIndex(bb.getR_LinkIndex());
        }

        bean.setR_Date(bb.getR_Date());
        bean.setR_Time(bb.getR_Time());

        //copy balance bean
        balanceCurrent = bean;

        return saveBillNoSQL(bean);
    }

    public boolean moveBalanceAll(String table, BalanceBean bean) {
        BalanceBean bill = bean;

        //### Save to balance ###
        bill.setR_Table(table);
        String tempRIndex = bill.getR_Index();
        bill.setR_Index(getIndexBalance(bill.getR_Table()));
        bill.setR_Time(bean.getR_Time());
        bill.setR_Date(bean.getR_Date());
        bill.setR_MoveFrom(tempRIndex);

        //copy balance bean
        this.balanceCurrent = bill;

        return saveBillNoSQL(bill);
    }

    public BalanceBean getCurrentBalance() {
        return balanceCurrent;
    }

    private boolean saveBillNoSQL(BalanceBean bean) {
        mysqlConnect.open(this.getClass());
        try {
            if (bean.getR_Date() == null) {
                bean.setR_Date(new Date());
            }
            if (bean.getR_Time() == null) {
                SimpleDateFormat sss = new SimpleDateFormat("HH:mm:ss");
                bean.setR_Time(sss.format(new Date()));
            }
            String kicprint = bean.getR_KicPrint();
            if (kicprint == null) {
                bean.setR_KicPrint("");
            }
            String sqlInsert = "insert into balance "
                    + "(R_Index,R_Table,R_Date,R_Time,Macno,"
                    + "Cashier,R_Emp,R_PluCode,R_PName,R_Unit,"
                    + "R_Group,R_Status,R_Normal,R_Discount,R_Service,"
                    + "R_Stock,R_Set,R_Vat,R_Type,R_ETD,R_Quan,R_Price,"
                    + "R_Total,R_PrType,R_PrCode,R_PrDisc,R_PrBath,"
                    + "R_PrAmt,R_DiscBath,R_PrCuType,R_PrCuQuan,R_PrCuAmt,"
                    + "R_Redule,R_Kic,R_KicPrint,R_Void,R_VoidUser,R_VoidTime,"
                    + "R_Opt1,R_Opt2,R_Opt3,R_Opt4,R_Opt5,R_Opt6,R_Opt7,R_Opt8,"
                    + "R_Opt9,R_PrCuCode,R_Serve,R_PrintOK,R_KicOK,StkCode,"
                    + "PosStk,R_PrChkType,R_PrQuan,R_PrSubType,R_PrSubCode,"
                    + "R_PrSubQuan,R_PrSubDisc,R_PrSubBath,R_PrSubAmt,R_PrSubAdj,"
                    + "R_PrCuDisc,R_PrCuBath,R_PrCuAdj,R_QuanCanDisc,R_Order,R_PItemNo,"
                    + "R_PKicQue,R_MemSum,R_MoveItem,R_MoveFrom,R_MoveUser,R_MoveFlag,"
                    + "R_MovePrint,R_Pause,R_PrVcType,R_PrVcCode,R_LinkIndex,R_VoidPause,R_SPIndex,VoidMSG,R_PEName) "
                    + "values('" + bean.getR_Index() + "','" + bean.getR_Table() + "',"
                    + "'" + DateUtil.getMySQL_Date(bean.getR_Date()) + "','" + bean.getR_Time() + "','"
                    + bean.getMacno() + "','" + bean.getCashier() + "','"
                    + bean.getR_Emp() + "','" + bean.getR_PluCode() + "','" + ThaiUtil.Unicode2ASCII(bean.getR_PName()) + "','"
                    + bean.getR_Unit() + "','" + bean.getR_Group() + "','" + bean.getR_Status() + "','"
                    + bean.getR_Normal() + "','" + bean.getR_Discount() + "','" + bean.getR_Service() + "','"
                    + bean.getR_Stock() + "','" + bean.getR_Set() + "','" + bean.getR_Vat() + "','"
                    + bean.getR_Type() + "','" + bean.getR_ETD() + "','" + bean.getR_Quan() + "','"
                    + bean.getR_Price() + "','" + bean.getR_Total() + "','" + bean.getR_PrType() + "','"
                    + bean.getR_PrCode() + "','" + bean.getR_PrDisc() + "','" + bean.getR_PrBath() + "','"
                    + bean.getR_PrAmt() + "','" + bean.getR_DiscBath() + "','" + bean.getR_PrCuType() + "','"
                    + bean.getR_PrCuQuan() + "','" + bean.getR_PrCuAmt() + "','" + bean.getR_Redule() + "','"
                    + bean.getR_Kic() + "','" + bean.getR_KicPrint() + "','" + bean.getR_Void() + "','"
                    + bean.getR_VoidUser() + "','" + bean.getR_VoidTime() + "','" + ThaiUtil.Unicode2ASCII(bean.getR_Opt1()) + "','"
                    + ThaiUtil.Unicode2ASCII(bean.getR_Opt2()) + "','" + ThaiUtil.Unicode2ASCII(bean.getR_Opt3()) + "','" + ThaiUtil.Unicode2ASCII(bean.getR_Opt4()) + "','"
                    + ThaiUtil.Unicode2ASCII(bean.getR_Opt5()) + "','" + ThaiUtil.Unicode2ASCII(bean.getR_Opt6()) + "','" + ThaiUtil.Unicode2ASCII(bean.getR_Opt7()) + "','"
                    + ThaiUtil.Unicode2ASCII(bean.getR_Opt8()) + "','" + ThaiUtil.Unicode2ASCII(bean.getR_Opt9()) + "','" + bean.getR_PrCuCode() + "','"
                    + bean.getR_Serve() + "','" + bean.getR_PrintOK() + "','" + bean.getR_KicOK() + "','"
                    + bean.getStkCode() + "','" + bean.getPosStk() + "','" + bean.getR_PrChkType() + "','"
                    + bean.getR_PrQuan() + "','" + bean.getR_PrSubType() + "','" + bean.getR_PrSubCode() + "','"
                    + bean.getR_PrSubQuan() + "','" + bean.getR_PrSubDisc() + "','" + bean.getR_PrSubBath() + "','"
                    + bean.getR_PrSubAmt() + "','" + bean.getR_PrSubAdj() + "','" + bean.getR_PrCuDisc() + "','"
                    + bean.getR_PrCuBath() + "','" + bean.getR_PrCuAdj() + "','" + bean.getR_QuanCanDisc() + "','"
                    + bean.getR_Order() + "','" + bean.getR_PItemNo() + "','" + bean.getR_PKicQue() + "','"
                    + bean.getR_MemSum() + "','" + bean.getR_MoveItem() + "','" + bean.getR_MoveFrom() + "','"
                    + bean.getR_MoveUser() + "','" + bean.getR_MoveFlag() + "','" + bean.getR_MovePrint() + "','"
                    + bean.getR_Pause() + "','','','" + bean.getR_LinkIndex() + "','','" + bean.getR_Index() + "','" + ThaiUtil.Unicode2ASCII(bean.getVoidMSG()) + "','" + bean.getR_PEName() + "')";
            int iUpdate = mysqlConnect.executeUpdate(sqlInsert);
            String sqlUpNull = "update balance set r_linkindex='' where r_linkindex=''";
            mysqlConnect.executeUpdate(sqlUpNull);
            //clear Option file...
            PublicVar.ClearOPT();
            return iUpdate > 0;
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);

            return false;
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public List<BalanceBean> getAllBalance(String table) {
        List<BalanceBean> beanData = new ArrayList<>();
        beanData.clear();

        String sql = "";
        try {
            mysqlConnect.open(this.getClass());
            sql = "select * from balance "
                    + "where R_Table='" + table + "' "
                    + "order by R_Index";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                while (rs.next()) {
                    BalanceBean balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(rs.getString("R_Unit"));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);

                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));
                    String r_linkIndex = rs.getString("R_LinkIndex");
                    if (r_linkIndex == null || r_linkIndex.equals("null")) {
                        r_linkIndex = "";
                    }
                    balanceBean.setR_LinkIndex(r_linkIndex);
                    try {
                        balanceBean.setR_Date(rs.getDate("R_Date"));
                    } catch (SQLException e) {
                        AppLogUtil.log(BalanceControl.class, "error" + sql, e);
                    }
                    beanData.add(balanceBean);
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error" + sql, e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return beanData;
    }

    public List<BalanceBean> getAllBalanceNewItemToKicTran(String table) {
        List<BalanceBean> beanData = new ArrayList<>();
        beanData.clear();

        String sql = "";
        try {
            mysqlConnect.open(this.getClass());
            sql = "select * from balance "
                    + "where R_Table='" + table + "' and r_pause='P' and r_kicPrint='' "
                    + "order by R_Index";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                while (rs.next()) {
                    BalanceBean balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(rs.getString("R_Unit"));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);

                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));
                    String r_linkIndex = rs.getString("R_LinkIndex");
                    if (r_linkIndex == null || r_linkIndex.equals("null")) {
                        r_linkIndex = "";
                    }
                    balanceBean.setR_LinkIndex(r_linkIndex);
                    try {
                        balanceBean.setR_Date(rs.getDate("R_Date"));
                    } catch (SQLException e) {
                        AppLogUtil.log(BalanceControl.class, "error" + sql, e);
                    }
                    beanData.add(balanceBean);
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error" + sql, e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return beanData;
    }

    public List<BalanceBean> getAllBalanceSum(String table) {
        List<BalanceBean> beanData = new ArrayList<>();
        beanData.clear();

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select g.sum_R_Quan,g.sum_R_Total,g.sum_R_DiscBath,g.sum_R_PrAmt,g.sum_R_PrsubAmt,g.sum_R_PrCuAmt,b.* "
                    + "from balance b "
                    + "inner join ("
                    + "select min(R_Index) min_index,"
                    + "sum(r_quan) sum_R_Quan,sum(r_total) sum_R_Total,"
                    + "sum(r_discbath) sum_R_DiscBath,sum(r_pramt) sum_R_PrAmt,"
                    + "sum(r_prsubAmt) sum_R_PrsubAmt,sum(r_prcuamt) sum_R_PrCuAmt "
                    + "from balance "
                    + "where r_table='" + table + "' "
                    + "and r_plucode<>'8899' "
                    + "group by r_plucode,r_etd,r_Pname,r_void,VoidMsg"
                    + ") g on b.R_Index=g.min_index "
                    + "order by b.r_index,b.r_time";
            ResultSet rs = mysqlConnect.executeQuery(sql);
            while (rs.next()) {
                BalanceBean balanceBean = new BalanceBean();
                balanceBean.setR_Index(rs.getString("R_Index"));
                balanceBean.setR_Table(rs.getString("R_Table"));
                balanceBean.setR_Time(rs.getString("R_Time"));
                balanceBean.setMacno(rs.getString("Macno"));
                balanceBean.setCashier(rs.getString("Cashier"));
                balanceBean.setR_Emp(rs.getString("R_Emp"));
                balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                balanceBean.setR_Unit(rs.getString("R_Unit"));
                balanceBean.setR_Group(rs.getString("R_Group"));
                balanceBean.setR_Status(rs.getString("R_Status"));
                balanceBean.setR_Normal(rs.getString("R_Normal"));
                balanceBean.setR_Discount(rs.getString("R_Discount"));
                balanceBean.setR_Service(rs.getString("R_Service"));
                balanceBean.setR_Stock(rs.getString("R_Stock"));
                balanceBean.setR_Set(rs.getString("R_Set"));
                balanceBean.setR_Vat(rs.getString("R_Vat"));
                balanceBean.setR_Type(rs.getString("R_Type"));
                balanceBean.setR_ETD(rs.getString("R_ETD"));
                balanceBean.setR_Quan(rs.getFloat("sum_R_Quan"));
                balanceBean.setR_Price(rs.getFloat("R_Price"));
                balanceBean.setR_Total(rs.getFloat("sum_R_Total"));
                String R_PrType = rs.getString("R_PrType");
                if (R_PrType == null) {
                    R_PrType = "";
                }
                balanceBean.setR_PrType(R_PrType);

                balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                balanceBean.setR_PrAmt(rs.getFloat("sum_R_PrAmt"));
                balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                balanceBean.setR_PrCuAmt(rs.getFloat("sum_R_PrCuAmt"));
                balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                balanceBean.setR_Kic(rs.getString("R_Kic"));
                balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                balanceBean.setR_Void(rs.getString("R_Void"));
                balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                balanceBean.setR_Serve(rs.getString("R_Serve"));
                balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                balanceBean.setStkCode(rs.getString("StkCode"));
                balanceBean.setPosStk(rs.getString("PosStk"));
                balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                balanceBean.setR_PrSubAmt(rs.getFloat("sum_R_PrsubAmt"));
                balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                balanceBean.setR_Order(rs.getString("R_Order"));
                balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                balanceBean.setR_Pause(rs.getString("R_Pause"));
                balanceBean.setR_LinkIndex(rs.getString("R_LinkIndex"));
                balanceBean.setR_DiscBath(rs.getFloat("sum_R_DiscBath"));

                try {
                    balanceBean.setR_Date(rs.getDate("R_Date"));
                } catch (SQLException e) {
                    AppLogUtil.log(BalanceControl.class, "error", e);
                }

                beanData.add(balanceBean);
            }

            String sql1 = "select * from balance "
                    + "where r_table='" + table + "' "
                    + "and r_void<>'V' "
                    + "and r_plucode='8899' "
                    + "order by r_index";
            ResultSet rs1 = mysqlConnect.executeQuery(sql1);
            while (rs1 != null && rs1.next()) {
                BalanceBean balanceBean = new BalanceBean();
                balanceBean.setR_Index(rs1.getString("R_Index"));
                balanceBean.setR_Table(rs1.getString("R_Table"));
                balanceBean.setR_Time(rs1.getString("R_Time"));
                balanceBean.setMacno(rs1.getString("Macno"));
                balanceBean.setCashier(rs1.getString("Cashier"));
                balanceBean.setR_Emp(rs1.getString("R_Emp"));
                balanceBean.setR_PluCode(rs1.getString("R_PluCode"));
                balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt1")) + " :OPEN-FOOD");
                balanceBean.setR_Unit(rs1.getString("R_Unit"));
                balanceBean.setR_Group(rs1.getString("R_Group"));
                balanceBean.setR_Status(rs1.getString("R_Status"));
                balanceBean.setR_Normal(rs1.getString("R_Normal"));
                balanceBean.setR_Discount(rs1.getString("R_Discount"));
                balanceBean.setR_Service(rs1.getString("R_Service"));
                balanceBean.setR_Stock(rs1.getString("R_Stock"));
                balanceBean.setR_Set(rs1.getString("R_Set"));
                balanceBean.setR_Vat(rs1.getString("R_Vat"));
                balanceBean.setR_Type(rs1.getString("R_Type"));
                balanceBean.setR_ETD(rs1.getString("R_ETD"));
                balanceBean.setR_Quan(rs1.getFloat("R_Quan"));
                balanceBean.setR_Price(rs1.getFloat("R_Price"));
                balanceBean.setR_Total(rs1.getFloat("R_Total"));
                String R_PrType = rs1.getString("R_PrType");
                if (R_PrType == null) {
                    R_PrType = "";
                }
                balanceBean.setR_PrType(R_PrType);

                balanceBean.setR_PrCode(rs1.getString("R_PrCode"));
                balanceBean.setR_PrDisc(rs1.getFloat("R_PrDisc"));
                balanceBean.setR_PrBath(rs1.getFloat("R_PrBath"));
                balanceBean.setR_PrAmt(rs1.getFloat("R_PrAmt"));
                balanceBean.setR_DiscBath(rs1.getFloat("R_DiscBath"));
                balanceBean.setR_PrCuType(rs1.getString("R_PrCuType"));
                balanceBean.setR_PrCuQuan(rs1.getFloat("R_PrCuQuan"));
                balanceBean.setR_PrCuAmt(rs1.getFloat("R_PrCuAmt"));
                balanceBean.setR_Redule(rs1.getFloat("R_Redule"));
                balanceBean.setR_Kic(rs1.getString("R_Kic"));
                balanceBean.setR_KicPrint(rs1.getString("R_KicPrint"));
                balanceBean.setR_Void(rs1.getString("R_Void"));
                balanceBean.setR_VoidUser(rs1.getString("R_VoidUser"));
                balanceBean.setR_VoidTime(rs1.getString("R_VoidTime"));
                balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt1")));
                balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt2")));
                balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt3")));
                balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt4")));
                balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt5")));
                balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt6")));
                balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt7")));
                balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt8")));
                balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt9")));
                balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs1.getString("VoidMSG")));
                balanceBean.setR_PrCuCode(rs1.getString("R_PrCuCode"));
                balanceBean.setR_Serve(rs1.getString("R_Serve"));
                balanceBean.setR_PrintOK(rs1.getString("R_PrintOK"));
                balanceBean.setR_KicOK(rs1.getString("R_KicOK"));
                balanceBean.setStkCode(rs1.getString("StkCode"));
                balanceBean.setPosStk(rs1.getString("PosStk"));
                balanceBean.setR_PrChkType(rs1.getString("R_PrChkType"));
                balanceBean.setR_PrQuan(rs1.getFloat("R_PrQuan"));
                balanceBean.setR_PrSubType(rs1.getString("R_PrSubType"));
                balanceBean.setR_PrSubCode(rs1.getString("R_PrSubCode"));
                balanceBean.setR_PrSubQuan(rs1.getFloat("R_PrSubQuan"));
                balanceBean.setR_PrSubDisc(rs1.getFloat("R_PrSubDisc"));
                balanceBean.setR_PrSubBath(rs1.getFloat("R_PrSubBath"));
                balanceBean.setR_PrSubAmt(rs1.getFloat("R_PrSubAmt"));
                balanceBean.setR_PrSubAdj(rs1.getFloat("R_PrSubAdj"));
                balanceBean.setR_PrCuDisc(rs1.getFloat("R_PrCuDisc"));
                balanceBean.setR_PrCuBath(rs1.getFloat("R_PrCuBath"));
                balanceBean.setR_PrCuAdj(rs1.getFloat("R_PrCuAdj"));
                balanceBean.setR_QuanCanDisc(rs1.getFloat("R_QuanCanDisc"));
                balanceBean.setR_Order(rs1.getString("R_Order"));
                balanceBean.setR_PItemNo(rs1.getInt("R_PItemNo"));
                balanceBean.setR_PKicQue(rs1.getInt("R_PKicQue"));
                balanceBean.setR_MemSum(rs1.getString("R_MemSum"));
                balanceBean.setR_MoveItem(rs1.getString("R_MoveItem"));
                balanceBean.setR_MoveFrom(rs1.getString("R_MoveFrom"));
                balanceBean.setR_MoveUser(rs1.getString("R_MoveUser"));
                balanceBean.setR_MoveFlag(rs1.getString("R_MoveFlag"));
                balanceBean.setR_MovePrint(rs1.getString("R_MovePrint"));
                balanceBean.setR_Pause(rs1.getString("R_Pause"));
                balanceBean.setR_LinkIndex(rs1.getString("R_LinkIndex"));

                try {
                    balanceBean.setR_Date(rs1.getDate("R_Date"));
                } catch (SQLException e) {
                    AppLogUtil.log(BalanceControl.class, "error", e);
                }

                beanData.add(balanceBean);
            }

            if (rs1 != null) {
                rs1.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return beanData;
    }

    public List<BalanceBean> getAllBalanceNoVoid(String table) {
        List<BalanceBean> beanData = new ArrayList<>();
        beanData.clear();

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select * from balance "
                    + "where R_Table='" + table + "' and r_void<>'V'"
                    + "order by R_ETD,R_Index,r_time";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                while (rs.next()) {
                    BalanceBean balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(rs.getString("R_Unit"));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);

                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));
                    balanceBean.setR_LinkIndex(rs.getString("R_LinkIndex"));
                    if (!balanceBean.getR_Opt1().equals("")) {
                        balanceBean.setR_Opt1("    *** " + rs.getString("R_Opt1"));
                    }
                    try {
                        balanceBean.setR_Date(rs.getDate("R_Date"));
                    } catch (SQLException e) {
                        AppLogUtil.log(BalanceControl.class, "error", e);
                    }

                    beanData.add(balanceBean);
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return beanData;
    }

    public List<BalanceBean> getAllBalanceNoVoidSum(String table) {
        List<BalanceBean> beanData = new ArrayList<>();
        beanData.clear();

        String sql = "";
        try {
            mysqlConnect.open(this.getClass());

            for (int i = 0; i <= 2; i++) {
                if (i == 0) {
                    sql = "select g.sumr_quan,g.sumr_total,g.sumr_pramt,g.sumr_prcuamt,b.* "
                            + "from balance b "
                            + "inner join ("
                            + "select min(R_Index) min_index,"
                            + "sum(r_quan) sumr_quan,sum(r_total) sumr_total,"
                            + "sum(r_pramt) sumr_pramt,sum(R_PrCuAmt) sumr_prcuamt "
                            + "from balance "
                            + "where r_table='" + table + "' "
                            + "and r_void<>'V' and r_plucode<>'8899' and r_normal='N' "
                            + "group by r_plucode,r_pname,r_etd"
                            + ") g on b.R_Index=g.min_index "
                            + "order by b.r_etd,b.r_normal,b.r_type,b.r_index,b.r_time";
                }
                if (i == 1) {
                    sql = "select g.sumr_quan,g.sumr_total,g.sumr_pramt,g.sumr_prcuamt,b.* "
                            + "from balance b "
                            + "inner join ("
                            + "select min(R_Index) min_index,"
                            + "sum(r_quan) sumr_quan,sum(r_total) sumr_total,"
                            + "sum(r_pramt) sumr_pramt,sum(R_PrCuAmt) sumr_prcuamt "
                            + "from balance "
                            + "where r_table='" + table + "' "
                            + "and r_void<>'V' and r_plucode<>'8899' and r_normal='C' "
                            + "group by r_plucode,r_pname,r_etd"
                            + ") g on b.R_Index=g.min_index "
                            + "order by b.r_etd,b.r_normal,b.r_type,b.r_index,b.r_time";
                }
                if (i == 2) {
                    sql = "select g.sumr_quan,g.sumr_total,g.sumr_pramt,g.sumr_prcuamt,b.* "
                            + "from balance b "
                            + "inner join ("
                            + "select min(R_Index) min_index,"
                            + "sum(r_quan) sumr_quan,sum(r_total) sumr_total,"
                            + "sum(r_pramt) sumr_pramt,sum(R_PrCuAmt) sumr_prcuamt "
                            + "from balance "
                            + "where r_table='" + table + "' "
                            + "and r_void<>'V' and r_plucode<>'8899' and r_normal='S' "
                            + "group by r_plucode,r_pname,r_etd"
                            + ") g on b.R_Index=g.min_index "
                            + "order by b.r_etd,b.r_normal,b.r_type,b.r_index,b.r_time";
                }
                try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                    double totalVat = 0;
                    while (rs.next()) {
                        BalanceBean balanceBean = new BalanceBean();
                        balanceBean.setR_Index(rs.getString("R_Index"));
                        balanceBean.setR_Table(rs.getString("R_Table"));
                        balanceBean.setR_Time(rs.getString("R_Time"));
                        balanceBean.setMacno(rs.getString("Macno"));
                        balanceBean.setCashier(rs.getString("Cashier"));
                        balanceBean.setR_Emp(rs.getString("R_Emp"));
                        balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                        if (PublicVar.languagePrint.equals("EN")) {
                            balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PEName")));
                        } else {
                            balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                        }
                        balanceBean.setR_Unit(rs.getString("R_Unit"));
                        balanceBean.setR_Group(rs.getString("R_Group"));
                        balanceBean.setR_Status(rs.getString("R_Status"));
                        balanceBean.setR_Normal(rs.getString("R_Normal"));
                        balanceBean.setR_Discount(rs.getString("R_Discount"));
                        balanceBean.setR_Service(rs.getString("R_Service"));
                        balanceBean.setR_Stock(rs.getString("R_Stock"));
                        balanceBean.setR_Set(rs.getString("R_Set"));
                        balanceBean.setR_Vat(rs.getString("R_Vat"));
                        balanceBean.setR_Total(rs.getFloat("sumr_total"));
                        if (balanceBean.getR_Vat().equals("V")) {
                            totalVat += balanceBean.getR_Total();
                            balanceBean.setR_totalVAT(totalVat);
                        }
                        balanceBean.setR_Type(rs.getString("R_Type"));
                        balanceBean.setR_ETD(rs.getString("R_ETD"));
                        balanceBean.setR_Quan(rs.getFloat("sumr_quan"));
                        balanceBean.setR_Price(rs.getFloat("R_Price"));

                        String R_PrType = rs.getString("R_PrType");
                        if (R_PrType == null) {
                            R_PrType = "";
                        }
                        balanceBean.setR_PrType(R_PrType);
                        balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                        balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                        balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                        balanceBean.setR_PrAmt(rs.getFloat("sumr_pramt"));
                        balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                        balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                        balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                        balanceBean.setR_PrCuAmt(rs.getFloat("sumr_prcuamt"));
                        balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                        balanceBean.setR_Kic(rs.getString("R_Kic"));
                        balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                        balanceBean.setR_Void(rs.getString("R_Void"));
                        balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                        balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                        balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                        balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                        balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                        balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                        balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                        balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                        balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                        balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                        balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                        balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                        balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                        balanceBean.setR_Serve(rs.getString("R_Serve"));
                        balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                        balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                        balanceBean.setStkCode(rs.getString("StkCode"));
                        balanceBean.setPosStk(rs.getString("PosStk"));
                        balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                        balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                        balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                        balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                        balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                        balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                        balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                        balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                        balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                        balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                        balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                        balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                        balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                        balanceBean.setR_Order(rs.getString("R_Order"));
                        balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                        balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                        balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                        balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                        balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                        balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                        balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                        balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                        balanceBean.setR_Pause(rs.getString("R_Pause"));
                        balanceBean.setR_LinkIndex(rs.getString("R_LinkIndex"));
                        if (!balanceBean.getR_Opt1().equals("")) {
                            balanceBean.setR_Opt1("    *** " + rs.getString("R_Opt1"));
                        }
                        try {
                            balanceBean.setR_Date(rs.getDate("R_Date"));
                        } catch (SQLException e) {
                            AppLogUtil.log(BalanceControl.class, "error", e);
                        }

                        beanData.add(balanceBean);
                    }
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error" + sql, e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        mysqlConnect.open(BalanceControl.class);
        try {
            String sql1 = "select * from balance "
                    + "where r_table='" + table + "' "
                    + "and r_void<>'V' "
                    + "and r_plucode='8899' "
                    + "order by r_index,"
                    + "r_time";
            try (ResultSet rs1 = mysqlConnect.executeQuery(sql1)) {
                while (rs1 != null && rs1.next()) {
                    BalanceBean balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs1.getString("R_Index"));
                    balanceBean.setR_Table(rs1.getString("R_Table"));
                    balanceBean.setR_Time(rs1.getString("R_Time"));
                    balanceBean.setMacno(rs1.getString("Macno"));
                    balanceBean.setCashier(rs1.getString("Cashier"));
                    balanceBean.setR_Emp(rs1.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs1.getString("R_PluCode"));
                    if (PublicVar.languagePrint.equals("EN")) {
                        balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs1.getString("R_PEName")));
                    } else {
                        balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs1.getString("R_PName")));
                    }
                    balanceBean.setR_Unit(rs1.getString("R_Unit"));
                    balanceBean.setR_Group(rs1.getString("R_Group"));
                    balanceBean.setR_Status(rs1.getString("R_Status"));
                    balanceBean.setR_Normal(rs1.getString("R_Normal"));
                    balanceBean.setR_Discount(rs1.getString("R_Discount"));
                    balanceBean.setR_Service(rs1.getString("R_Service"));
                    balanceBean.setR_Stock(rs1.getString("R_Stock"));
                    balanceBean.setR_Set(rs1.getString("R_Set"));
                    balanceBean.setR_Vat(rs1.getString("R_Vat"));
                    balanceBean.setR_Type(rs1.getString("R_Type"));
                    balanceBean.setR_ETD(rs1.getString("R_ETD"));
                    balanceBean.setR_Quan(rs1.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs1.getFloat("R_Price"));
                    balanceBean.setR_Total(rs1.getFloat("r_total"));
                    String R_PrType = rs1.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);

                    balanceBean.setR_PrCode(rs1.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs1.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs1.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs1.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs1.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs1.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs1.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs1.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs1.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs1.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs1.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs1.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs1.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs1.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs1.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs1.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs1.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs1.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs1.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs1.getString("R_KicOK"));
                    balanceBean.setStkCode(rs1.getString("StkCode"));
                    balanceBean.setPosStk(rs1.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs1.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs1.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs1.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs1.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs1.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs1.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs1.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs1.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs1.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs1.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs1.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs1.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs1.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs1.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs1.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs1.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs1.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs1.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs1.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs1.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs1.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs1.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs1.getString("R_Pause"));
                    balanceBean.setR_LinkIndex(rs1.getString("R_LinkIndex"));
                    if (!balanceBean.getR_Opt1().equals("")) {
                        balanceBean.setR_Opt1("    *** " + rs1.getString("R_Opt1"));
                    }
                    try {
                        balanceBean.setR_Date(rs1.getDate("R_Date"));
                    } catch (SQLException e) {
                        AppLogUtil.log(BalanceControl.class, "error", e);
                    }
                    beanData.add(balanceBean);
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(BalanceControl.class);
        }

        return beanData;
    }

    public List<BalanceBean> getBalanceIndex(String R_Index) {
        List<BalanceBean> beanData = new ArrayList<>();

        mysqlConnect.open(this.getClass());
        try {
            String sql = "select * from balance where R_Index='" + R_Index + "'";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                while (rs.next()) {
                    BalanceBean balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(rs.getString("R_Unit"));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);
                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));
                    balanceBean.setR_LinkIndex(rs.getString("R_LinkIndex"));
                    balanceBean.setR_PEName(rs.getString("R_PEName"));

                    try {
                        balanceBean.setR_Date(rs.getDate("R_Date"));
                    } catch (SQLException e) {
                        AppLogUtil.log(BalanceControl.class, "error", e);
                    }

                    beanData.add(balanceBean);
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return beanData;
    }

    public List<BalanceBean> getAllBalancePromotion(String table) {
        List<BalanceBean> beanData = new ArrayList<>();

        mysqlConnect.open(this.getClass());
        try {
            String sql = "select b.* from balance b "
                    + "inner join ("
                    + "select min(R_Index) min_index "
                    + "from balance "
                    + "where R_Table='" + table + "' "
                    + "and R_Discount='Y' "
                    + "and R_Void <> 'V' "
                    + "group by R_PluCode"
                    + ") g on b.R_Index=g.min_index "
                    + "order by b.R_PluCode,b.R_Index";
            ResultSet rs = mysqlConnect.executeQuery(sql);
            while (rs.next()) {
                BalanceBean balanceBean = new BalanceBean();
                balanceBean.setR_Index(rs.getString("R_Index"));
                balanceBean.setR_Table(rs.getString("R_Table"));
                balanceBean.setR_Time(rs.getString("R_Time"));
                balanceBean.setMacno(rs.getString("Macno"));
                balanceBean.setCashier(rs.getString("Cashier"));
                balanceBean.setR_Emp(rs.getString("R_Emp"));
                balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                balanceBean.setR_Unit(rs.getString("R_Unit"));
                balanceBean.setR_Group(rs.getString("R_Group"));
                balanceBean.setR_Status(rs.getString("R_Status"));
                balanceBean.setR_Normal(rs.getString("R_Normal"));
                balanceBean.setR_Discount(rs.getString("R_Discount"));
                balanceBean.setR_Service(rs.getString("R_Service"));
                balanceBean.setR_Stock(rs.getString("R_Stock"));
                balanceBean.setR_Set(rs.getString("R_Set"));
                balanceBean.setR_Vat(rs.getString("R_Vat"));
                balanceBean.setR_Type(rs.getString("R_Type"));
                balanceBean.setR_ETD(rs.getString("R_ETD"));
                balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                balanceBean.setR_Price(rs.getFloat("R_Price"));
                balanceBean.setR_Total(rs.getFloat("R_Total"));
                String R_PrType = rs.getString("R_PrType");
                if (R_PrType == null) {
                    R_PrType = "";
                }
                balanceBean.setR_PrType(R_PrType);

                balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                balanceBean.setR_Kic(rs.getString("R_Kic"));
                balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                balanceBean.setR_Void(rs.getString("R_Void"));
                balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                balanceBean.setR_Serve(rs.getString("R_Serve"));
                balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                balanceBean.setStkCode(rs.getString("StkCode"));
                balanceBean.setPosStk(rs.getString("PosStk"));
                balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                balanceBean.setR_Order(rs.getString("R_Order"));
                balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                balanceBean.setR_Pause(rs.getString("R_Pause"));

                try {
                    balanceBean.setR_Date(rs.getDate("R_Date"));
                } catch (SQLException e) {
                    AppLogUtil.log(BalanceControl.class, "error", e);
                }

                //balanceBean.setR_CashCard(""+rs.getFloat("R_CashCard"));
                beanData.add(balanceBean);
            }

            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return beanData;
    }

    public void updateTableHold(String table, String emp) {
        String date_default = "1899-12-30";

        try {
            mysqlConnect.open(this.getClass());
            String sql = "update tablefile set "
                    + "TOnAct='N',"
                    + "TCurTime=curtime(),"
                    + "Service='" + POSConfigSetup.Bean().getP_Service() + "',"
                    + "MemBegin='" + date_default + "',"
                    + "MemEnd='" + date_default + "' "
                    + "where tcode='" + table + "' "
                    + "and tOnAct='Y'";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public String getIndexBalance(String R_Table) {
        String index = R_Table + "/001";

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select max(R_Index) R_Index "
                    + "from balance "
                    + "where R_Table = '" + R_Table + "' "
                    + "order by R_Index";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                String R_Index;
                boolean notfound = false;
                while (rs.next()) {
                    notfound = true;
                    R_Index = rs.getString("R_Index");
                    if (R_Index == null) {
                        break;
                    }
                    String[] data = R_Index.split("/");
                    int id;
                    try {
                        id = Integer.parseInt(data[1]);
                        id = id + 1;
                    } catch (NumberFormatException e) {
                        AppLogUtil.log(BalanceControl.class, "error", e);
                        id = 1;
                    }
                    if (id < 10) {
                        index = R_Table + "/00" + id;
                    } else if (id < 100) {
                        index = R_Table + "/0" + id;
                    } else if (id < 1000) {
                        index = R_Table + "/" + id;
                    }
                }
                rs.close();
                if (!notfound) {
                    index = R_Table + "/001";
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
            index = R_Table + "/001";
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return index;
    }

    public void setDefaultBalance(String table) {
        try {
            mysqlConnect.open(this.getClass());
            mysqlConnect.executeUpdate("delete from balance where R_Table='" + table + "'");
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public BalanceBean getProduct(String PCode, String R_Index) {
        BalanceBean balanceBean = new BalanceBean();

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select * from balance "
                    + "where R_PluCode='" + PCode + "' "
                    + "and R_Index='" + R_Index + "'";
            try (Statement stmt = mysqlConnect.getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(ThaiUtil.ASCII2Unicode(rs.getString("R_Unit")));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);
                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));
                }
                rs.close();
                stmt.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return balanceBean;
    }

    public BalanceBean getBalanceIndex(String Table, String R_Index) {
        BalanceBean balanceBean = null;

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select * from balance where R_Table='" + Table + "' "
                    + "and R_Index='" + R_Index + "' limit 1";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                if (rs.next()) {
                    balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Date(rs.getDate("R_Date"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(ThaiUtil.ASCII2Unicode(rs.getString("R_Unit")));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);
                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));

                    balanceBean.setR_LinkIndex(rs.getString("R_LinkIndex"));
                    balanceBean.setR_SPIndex(rs.getString("R_SPIndex"));
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
            return null;
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return balanceBean;
    }

    public List<BalanceBean> getBalanceIndexVoid(String Table) {
        List<BalanceBean> list = new ArrayList<>();

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select * "
                    + "from balance "
                    + "where r_table='" + Table + "' "
                    + "and r_void='V' "
                    + "and r_pause='Y' "
                    + "and r_kicprint=''";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                while (rs.next()) {
                    BalanceBean balanceBean = new BalanceBean();
                    balanceBean.setR_Index(rs.getString("R_Index"));
                    balanceBean.setR_Table(rs.getString("R_Table"));
                    balanceBean.setR_Time(rs.getString("R_Time"));
                    balanceBean.setMacno(rs.getString("Macno"));
                    balanceBean.setCashier(rs.getString("Cashier"));
                    balanceBean.setR_Emp(rs.getString("R_Emp"));
                    balanceBean.setR_PluCode(rs.getString("R_PluCode"));
                    balanceBean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("R_PName")));
                    balanceBean.setR_Unit(ThaiUtil.ASCII2Unicode(rs.getString("R_Unit")));
                    balanceBean.setR_Group(rs.getString("R_Group"));
                    balanceBean.setR_Status(rs.getString("R_Status"));
                    balanceBean.setR_Normal(rs.getString("R_Normal"));
                    balanceBean.setR_Discount(rs.getString("R_Discount"));
                    balanceBean.setR_Service(rs.getString("R_Service"));
                    balanceBean.setR_Stock(rs.getString("R_Stock"));
                    balanceBean.setR_Set(rs.getString("R_Set"));
                    balanceBean.setR_Vat(rs.getString("R_Vat"));
                    balanceBean.setR_Type(rs.getString("R_Type"));
                    balanceBean.setR_ETD(rs.getString("R_ETD"));
                    balanceBean.setR_Quan(rs.getFloat("R_Quan"));
                    balanceBean.setR_Price(rs.getFloat("R_Price"));
                    balanceBean.setR_Total(rs.getFloat("R_Total"));
                    String R_PrType = rs.getString("R_PrType");
                    if (R_PrType == null) {
                        R_PrType = "";
                    }
                    balanceBean.setR_PrType(R_PrType);
                    balanceBean.setR_PrCode(rs.getString("R_PrCode"));
                    balanceBean.setR_PrDisc(rs.getFloat("R_PrDisc"));
                    balanceBean.setR_PrBath(rs.getFloat("R_PrBath"));
                    balanceBean.setR_PrAmt(rs.getFloat("R_PrAmt"));
                    balanceBean.setR_DiscBath(rs.getFloat("R_DiscBath"));
                    balanceBean.setR_PrCuType(rs.getString("R_PrCuType"));
                    balanceBean.setR_PrCuQuan(rs.getFloat("R_PrCuQuan"));
                    balanceBean.setR_PrCuAmt(rs.getFloat("R_PrCuAmt"));
                    balanceBean.setR_Redule(rs.getFloat("R_Redule"));
                    balanceBean.setR_Kic(rs.getString("R_Kic"));
                    balanceBean.setR_KicPrint(rs.getString("R_KicPrint"));
                    balanceBean.setR_Void(rs.getString("R_Void"));
                    balanceBean.setR_VoidUser(rs.getString("R_VoidUser"));
                    balanceBean.setR_VoidTime(rs.getString("R_VoidTime"));
                    balanceBean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                    balanceBean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                    balanceBean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                    balanceBean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                    balanceBean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                    balanceBean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                    balanceBean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                    balanceBean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                    balanceBean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));
                    balanceBean.setVoidMSG(ThaiUtil.ASCII2Unicode(rs.getString("VoidMSG")));
                    balanceBean.setR_PrCuCode(rs.getString("R_PrCuCode"));
                    balanceBean.setR_Serve(rs.getString("R_Serve"));
                    balanceBean.setR_PrintOK(rs.getString("R_PrintOK"));
                    balanceBean.setR_KicOK(rs.getString("R_KicOK"));
                    balanceBean.setStkCode(rs.getString("StkCode"));
                    balanceBean.setPosStk(rs.getString("PosStk"));
                    balanceBean.setR_PrChkType(rs.getString("R_PrChkType"));
                    balanceBean.setR_PrQuan(rs.getFloat("R_PrQuan"));
                    balanceBean.setR_PrSubType(rs.getString("R_PrSubType"));
                    balanceBean.setR_PrSubCode(rs.getString("R_PrSubCode"));
                    balanceBean.setR_PrSubQuan(rs.getFloat("R_PrSubQuan"));
                    balanceBean.setR_PrSubDisc(rs.getFloat("R_PrSubDisc"));
                    balanceBean.setR_PrSubBath(rs.getFloat("R_PrSubBath"));
                    balanceBean.setR_PrSubAmt(rs.getFloat("R_PrSubAmt"));
                    balanceBean.setR_PrSubAdj(rs.getFloat("R_PrSubAdj"));
                    balanceBean.setR_PrCuDisc(rs.getFloat("R_PrCuDisc"));
                    balanceBean.setR_PrCuBath(rs.getFloat("R_PrCuBath"));
                    balanceBean.setR_PrCuAdj(rs.getFloat("R_PrCuAdj"));
                    balanceBean.setR_QuanCanDisc(rs.getFloat("R_QuanCanDisc"));
                    balanceBean.setR_Order(rs.getString("R_Order"));
                    balanceBean.setR_PItemNo(rs.getInt("R_PItemNo"));
                    balanceBean.setR_PKicQue(rs.getInt("R_PKicQue"));
                    balanceBean.setR_MemSum(rs.getString("R_MemSum"));
                    balanceBean.setR_MoveItem(rs.getString("R_MoveItem"));
                    balanceBean.setR_MoveFrom(rs.getString("R_MoveFrom"));
                    balanceBean.setR_MoveUser(rs.getString("R_MoveUser"));
                    balanceBean.setR_MoveFlag(rs.getString("R_MoveFlag"));
                    balanceBean.setR_MovePrint(rs.getString("R_MovePrint"));
                    balanceBean.setR_Pause(rs.getString("R_Pause"));

                    list.add(balanceBean);
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
            return null;
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return list;
    }

    public void deleteBalance(String r_Table, String r_PluCode, String r_Index) {
        try {
            mysqlConnect.open(this.getClass());
            String sql = "delete from balance "
                    + "where R_Table = '" + r_Table + "' "
                    + "and R_PluCode = '" + r_PluCode + "' "
                    + "and R_Index = '" + r_Index + "'";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
                stmt.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void deleteProduct(String table, String PCode, String R_Index) {
        try {
            mysqlConnect.open(this.getClass());
            String sql = "delete from balance "
                    + "where R_Index='" + R_Index + "' "
                    + "and R_Table='" + table + "' ";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
                stmt.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public boolean backupBalance(String tableNo) {
        try {
            mysqlConnect.open(this.getClass());
            String sql = "delete from temp_balance";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);

                sql = "insert into temp_balance select * from balance where R_Table='" + tableNo + "';";
                stmt.executeUpdate(sql);
                stmt.close();
            }

            return true;
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
            try {
                try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                    stmt.executeUpdate("drop table if exists temp_balance;");
                    stmt.executeUpdate("create table temp_balance select * from balance limit 0,0;");
                    stmt.close();
                }
            } catch (SQLException e1) {
                AppLogUtil.log(BalanceControl.class, "error", e1);
            }
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return false;
    }

    public boolean restoreBalance(String tableNo, String table2) {
        try {
            mysqlConnect.open(this.getClass());
            Statement stmt = mysqlConnect.getConnection().createStatement();

            // clear table 1
            String sql = "delete from balance where R_Table='" + tableNo + "'";
            stmt.executeUpdate(sql);

            // clear table 1-1
            stmt.executeUpdate("delete from balance where R_Table='" + table2 + "'");
            stmt.executeUpdate("insert into balance select * from temp_balance where R_Table='" + tableNo + "';");
            stmt.executeUpdate("delete from temp_balance");
            stmt.close();
            return true;
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return false;
    }

    public boolean copyProductTo(String table1, String table2, String R_Index, String PCode, ProductBean product) {
        BalanceControl balanceControl = AppContext.getBalanceControl();
        BalanceBean bean = balanceControl.getBalanceIndex(table1, R_Index);
        if (bean == null) {
            return false;
        }
        bean.setR_Index(getIndexBalance(table2));
        bean.setR_Table(table2);
        if (bean.getR_LinkIndex().split("/").length > 1) {
            String getIndex = bean.getR_LinkIndex().split("/")[1];
            bean.setR_LinkIndex(table2 + "/" + getIndex);
        }

        return saveBalance(bean);
    }

    public void updateProSerTable(String table, MemberBean memberBean) {
        //คำนวนโปรโมชั่น
        try {
            mysqlConnect.open(BalanceControl.class);
            String sql = "select procode,prodesc,pdate1,pdate2,ptype,psum1 from protab;";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                while (rs.next()) {
                    int dateEXP = Integer.parseInt(rs.getString("pdate2").replace("-", ""));
                    int nowDate = Integer.parseInt(dateUtil.GetCurrentDate().replace("-", ""));
                    if (dateEXP >= nowDate) {
                        PromotionControl proControl = AppContext.getPromotionControl();
                        proControl.updatePromotion(table);
                    }
                }
                rs.close();
            }
        } catch (NumberFormatException | SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(BalanceControl.class);
        }

        if (memberBean != null) {
            //คำนวน VIPDiscount
            updateProSerTableMem(table, memberBean);

            // ให้ส่วนลดสมาชิก
            MemberControl memControl = AppContext.getMemberControl();
            memControl.updateMemberDiscount(table, memberBean);
        }

        //คำนวณส่วนลด
        DiscountControl discControl = AppContext.getDiscountControl();
        discControl.updateDiscount(table);

        //คำนวน % ชาร์จเครดิต
        //คำนวณค่าบริการ + คำนวณภาษีมูลค่าเพิ่ม
        ServiceControl serviceControl = AppContext.getServiceControl();
        serviceControl.updateService(table);
    }

    public static void updateProSerTableMem(String table, MemberBean memberBean) {
        if (memberBean != null) {
            MemberControl memControl = AppContext.getMemberControl();
            memControl.updateMemberAllBalance(table, memberBean);
        }
    }

    public static void updateProSerTableMemVIP(String table, String discountRate) {
        MemberControl memControl = AppContext.getMemberControl();
        memControl.updateMemVIPAllBalance(table, discountRate);
    }

    public String GetDiscount(String table) {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        double discount = 0.00;

        try {
            mysqlConnect.open(BalanceControl.class);
            String sql = "select sum(R_PrAmt) + sum(R_Discbath) discount from balance where r_table='" + table + "' and r_void<>'V'";
            try (ResultSet rs = mysqlConnect.executeQuery(sql)) {
                if (rs.next()) {
                    discount = rs.getDouble("discount");
                } else {
                    return 0.00 + "";
                }
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(BalanceControl.class);
        }

        return df.format(discount);
    }

    public List<BalanceBean> getBalanceForPDA() {
        List<BalanceBean> listBalance = new ArrayList<>();

        mysqlConnect.open(BalanceControl.class);
        try {
            String sql = "select b.r_table,b.PDAEMP "
                    + "from balance b "
                    + "inner join ("
                    + "select min(R_Index) min_index "
                    + "from balance "
                    + "where PDAPrintCheck='Y' "
                    + "group by r_table"
                    + ") g on b.R_Index=g.min_index "
                    + "order by b.r_time";
            ResultSet rs = mysqlConnect.executeQuery(sql);
            while (rs.next()) {
                BalanceBean bean = new BalanceBean();
                bean.setR_Table(rs.getString("r_table"));
                bean.setR_Emp(ThaiUtil.ASCII2Unicode(rs.getString("PDAEMP")));

                listBalance.add(bean);
            }
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(BalanceControl.class);
        }

        return listBalance;
    }

    public void updatePDACheck(String table) {
        try {
            mysqlConnect.open(BalanceControl.class);
            String sql = "update balance set PDAPrintCheck='N' where r_table='" + table + "';";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(BalanceControl.class);
        }
    }

    public List<BalanceBean> loadTableBalance(String tableNo) {
        List<BalanceBean> listBalance = new ArrayList<>();
        listBalance.clear();

        try {
            mysqlConnect.open(this.getClass());
            String sql = "select * from balance where r_table='" + tableNo + "' order by r_index, r_etd limit 500";
            ResultSet rs = mysqlConnect.executeQuery(sql);
            while (rs.next()) {
                BalanceBean bean = new BalanceBean();
                bean.setR_LinkIndex(rs.getString("r_linkindex"));
                bean.setR_Index(rs.getString("r_index"));
                bean.setR_Void(rs.getString("r_void"));
                bean.setR_ETD(rs.getString("R_ETD"));
                bean.setR_PName(ThaiUtil.ASCII2Unicode(rs.getString("r_pname")));
                bean.setR_PluCode(rs.getString("r_plucode"));
                bean.setR_Quan(rs.getDouble("r_quan"));
                bean.setR_Price(rs.getDouble("r_price"));
                bean.setR_Total(rs.getDouble("r_total"));
                bean.setR_Void(rs.getString("r_void"));
                bean.setR_KicPrint(rs.getString("r_kicprint"));
                bean.setR_KicOK(rs.getString("r_kicok"));
                bean.setR_PrType(rs.getString("r_prtype"));
                bean.setR_Index(rs.getString("r_index"));
                bean.setR_Pause(rs.getString("r_pause"));
                bean.setR_Emp(rs.getString("r_emp"));
                bean.setR_Time(rs.getString("r_time"));
                bean.setR_Opt1(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt1")));
                bean.setR_Opt2(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt2")));
                bean.setR_Opt3(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt3")));
                bean.setR_Opt4(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt4")));
                bean.setR_Opt5(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt5")));
                bean.setR_Opt6(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt6")));
                bean.setR_Opt7(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt7")));
                bean.setR_Opt8(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt8")));
                bean.setR_Opt9(ThaiUtil.ASCII2Unicode(rs.getString("R_Opt9")));

                listBalance.add(bean);
            }
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return listBalance;
    }

    public List<BalanceBean> getBalanceByRLinkIndex(String R_Index) {
        List<BalanceBean> listBalance = new ArrayList<>();
        listBalance.clear();

        mysqlConnect.open(BalanceControl.class);
        try {
            String sql = "select R_Index, R_LinkIndex from balance where R_LinkIndex='" + R_Index + "'";
            try (Statement stmt = mysqlConnect.getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    BalanceBean bean = new BalanceBean();
                    bean.setR_Index(rs.getString("R_Index"));

                    listBalance.add(bean);
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

        return listBalance;
    }

    public void updateBalanceRKicByMacno(String MacNo) {
        String sql = "update balance set r_kic='0' "
                + "where r_kicprint<>'P' "
                + "and macno='" + MacNo + "';";
        try {
            mysqlConnect.open(BalanceControl.class);
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

    }

    public void updateBalanceRKicByTableNo(String tableNo) {
        String sql = "update balance set r_kic='0' "
                + "where r_kicprint<>'P' "
                + "and r_table='" + tableNo + "';";
        try {
            mysqlConnect.open(BalanceControl.class);
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

    }

    public void updateVoidByTableNoAndPrCode(String tableNo) {
        mysqlConnect.open();
        try {
            String sqlUpdatePro = "update balance set "
                    + "R_PrType='-P',"
                    + "R_PRDisc='0',"
                    + "R_PRAmt='0',"
                    + "R_PrQuan='0',"
                    + "R_PrChkType='',"
                    + "R_QuanCanDisc=R_Quan "
                    + "where R_Table='" + tableNo + "' "
                    + "and r_PrCode<>'' ";
            mysqlConnect.executeUpdate(sqlUpdatePro);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

    }

    public void updateRVoidByTableNoAndRIndex(BalanceBean bean, String voidMsg, String cashier) {
        mysqlConnect.open(BalanceControl.class);
        try {
            String updBalance = "update balance "
                    + "set r_void='" + bean.getR_Void() + "',"
                    + "cashier='" + cashier + "',"
                    + "r_emp='" + bean.getR_Emp() + "',"
                    + "r_voiduser='" + bean.getR_VoidUser() + "',"
                    + "r_voidtime='" + bean.getR_VoidTime() + "',"
                    + "r_discbath='" + bean.getR_DiscBath() + "',"
                    + "r_kicprint='',"
                    + "r_opt9='" + ThaiUtil.Unicode2ASCII(voidMsg) + "',"
                    + "voidmsg='" + ThaiUtil.Unicode2ASCII(voidMsg) + "' "
                    + "where r_index='" + bean.getR_Index() + "' "
                    + "and r_table='" + bean.getR_Table() + "'";
            mysqlConnect.executeUpdate(updBalance);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

    }

    public void updateBalanceByRTableRIndex(BalanceBean bean, String cashier, String voidMsg) {
        String updateBalance = "update balance "
                + "set r_void='" + bean.getR_Void() + "',"
                + "cashier='" + cashier + "',"
                + "r_emp='" + bean.getR_Emp() + "',"
                + "r_opt9='" + ThaiUtil.Unicode2ASCII(voidMsg) + "',"
                + "voidmsg='" + ThaiUtil.Unicode2ASCII(voidMsg) + "' "
                + "r_kicprint='' "
                + "where r_index='" + bean.getR_Index() + "' "
                + "and r_table='" + bean.getR_Table() + "'";
        mysqlConnect.executeUpdate(updateBalance);
    }

    public void updateBalanceByKicPrintIsPAndPrintOKIsY(String tableNo) {
        mysqlConnect.open();
        try {
            String sql = "update balance "
                    + "set r_kicprint='P',"
                    + "r_pause='Y' "
                    + "where r_table='" + tableNo + "' "
                    + "and trantype is null "
                    + "and r_kicprint<>'P' "
                    + "and r_printOk='Y' "
                    + "and r_kic<>'' ";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }
    }

    public void updateRKicByKicPrintNotPAndRTable(String tableNo) {
        mysqlConnect.open(this.getClass());
        try {
            String sql = "update balance "
                    + "set R_Kicprint='P' "
                    + "where r_kicprint<>'P' "
                    + "and r_table='" + tableNo + "';";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }
    }

    public void updateROpt1ByRTable(String opt, String index, String tableNo, String pCode) {
        mysqlConnect.open(this.getClass());
        try {
            String sql = "update balance "
                    + "set R_Opt1='" + opt + "',"
                    + "R_LinkIndex='" + index + "' "
                    + "where R_Table='" + tableNo + "' "
                    + "and R_PluCode='" + pCode + "' "
                    + "and R_LinkIndex=''";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

    }

    public void updateQuanCanDiscByTableAndPrCode(String tableNo) {
        mysqlConnect.open();
        try {
            String sql = "update balance set "
                    + "R_PrType='-P',"
                    + "R_PRDisc='0',"
                    + "R_PRAmt='0',"
                    + "R_PrQuan='0',"
                    + "R_PrChkType='',"
                    + "R_QuanCanDisc=R_Quan "
                    + "where R_Table='" + tableNo + "' "
                    + "and r_PrCode<>'' ";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }
    }

    public boolean deleteBalanceByRIndexAndRPause(String r_index) {
        mysqlConnect.open(this.getClass());
        try {
            String sql = "delete from balance "
                    + "where r_index='" + r_index + "' "
                    + "and r_pause='P' and r_kicprint<>'P'";
            return mysqlConnect.executeUpdate(sql) > 0;
        } catch (Exception e) {
            AppLogUtil.log(TableFileControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }
        return false;
    }

    public void deleteBalanceWhereRIndexAndRPauseIsP(String r_Index) {
        mysqlConnect.open(this.getClass());
        String sqlDel = "delete from balance "
                + "where r_index='" + r_Index + "' "
                + "and r_pause='P'";
        mysqlConnect.executeUpdate(sqlDel);
    }

    public void updateRPrintOKKicPrintByRTable(String tableNo) {
        mysqlConnect.open(this.getClass());
        try {
            String sql = "update balance set "
                    + "R_PrintOK='Y', "
                    + "R_KicPrint='' ,"
                    + "r_pause='P' "
                    + "where r_table='" + tableNo + "' ";
            mysqlConnect.executeUpdate(sql);
        } catch (Exception e) {
            AppLogUtil.log(TableFileControl.class, "error", e);
        } finally {
            mysqlConnect.close();
        }

    }

    // ===================================================================
    // RabbitMQ / Cloud customer order  (food-ordering-service -> KIC print)
    // ===================================================================

    /**
     * บันทึก order ที่รับมาจาก RabbitMQ ลงตาราง balance + อัปเดตสถานะโต๊ะ
     * รายการที่ถูกบันทึกจะถูก mark เป็น {@code TranType='PDA'} เพื่อให้
     * loop {@code kicPrintFromPDA()} ใน PrintToKic ดึงไปพิมพ์ออกครัวต่อ
     *
     * @return จำนวนรายการ (balance rows) ที่บันทึกสำเร็จ, 0 ถ้าไม่มีอะไรถูกบันทึก
     */
    public int saveFromCloudCustomerOrder(RabbitMQOrderBean orderBean) {
        if (orderBean == null || orderBean.getTableNumber() == null
                || orderBean.getTableNumber().trim().isEmpty()) {
            AppLogUtil.error(BalanceControl.class, "saveFromCloudCustomerOrder: tableNumber ว่าง");
            return 0;
        }

        String tableNo = charEngCheck(orderBean.getTableNumber().trim());
        ProductControl productControl = AppContext.getProductControl();

        // getIndexBalance คืน index ถัดไป เช่น A1/003 -> เริ่มนับจากเลขนี้
        String nextIndex = getIndexBalance(tableNo);
        int baseNumber;
        try {
            baseNumber = Integer.parseInt(nextIndex.split("/")[1]);
        } catch (RuntimeException e) {
            baseNumber = 1;
        }

        int saved = 0;
        int offset = 0;
        List<String> savedIndexes = new ArrayList<>();
        for (ItemDetail item : orderBean.getItemDetails()) {
            String pcode = item.getCode();
            if (pcode == null || pcode.trim().isEmpty()) {
                AppLogUtil.warn(BalanceControl.class,
                        "ข้าม item ไม่มีรหัสสินค้า (name=" + item.getName() + ")");
                continue;
            }

            ProductBean product = productControl.getProductByPCode(pcode);
            if (product == null || product.getPCode() == null || product.getPCode().isEmpty()) {
                AppLogUtil.warn(BalanceControl.class,
                        "ไม่พบสินค้ารหัส " + pcode + " ใน product — ข้ามรายการนี้");
                continue;
            }

            String rIndex = tableNo + "/" + String.format("%03d", baseNumber + offset);
            String[] options = getMenuOptions(item.getSpecialInstructions());

            BalanceBean bean = new BalanceBean();
            bean.setR_Index(rIndex);
            bean.setR_Table(tableNo);
            bean.setCashier("");
            bean.setR_Emp("");
            bean.setR_PluCode(pcode);
            bean.setR_Quan(item.getQuantity());
            bean.setR_Price(item.getPrice());
            bean.setR_ETD(convertToETD(item.getDiningOption()));
            bean.setR_KicPrint("");
            bean.setR_Pause("P");
            bean.setR_LinkIndex("");
            bean.setStkCode("");
            bean.setVoidMSG("");
            bean.setR_PrSubType("");
            bean.setR_PrSubCode("");
            bean.setR_PrSubQuan(0);
            bean.setR_PrSubDisc(0);
            bean.setR_PrSubBath(0);
            bean.setR_PrSubAmt(0);
            bean.setR_QuanCanDisc(item.getQuantity());
            bean.setR_Opt1(options[0]);
            bean.setR_Opt2(options[1]);
            bean.setR_Opt3(options[2]);
            bean.setR_Opt4(options[3]);
            bean.setR_Opt5(options[4]);
            bean.setR_Opt6(options[5]);
            bean.setR_Opt7(options[6]);
            bean.setR_Opt8(options[7]);
            bean.setR_Opt9("");

            boolean ok = saveBalance(bean);
            if (ok) {
                saved++;
                offset++;
                savedIndexes.add(rIndex);
                AppLogUtil.info(BalanceControl.class,
                        "cloud order -> balance " + rIndex + " " + pcode + " x" + item.getQuantity());
            } else {
                AppLogUtil.error(BalanceControl.class,
                        "บันทึก balance ไม่สำเร็จ index=" + rIndex + " pcode=" + pcode);
            }
        }

        if (saved > 0) {
            markCloudOrderRowsAsPDA(tableNo, savedIndexes);
            updateTableFileSummary(orderBean, tableNo);
        }

        return saved;
    }

    /**
     * mark เฉพาะแถวที่เพิ่งบันทึกให้เป็น PDA order (ระบุด้วย R_Index ที่แน่นอน)
     * เพื่อให้ PrintToKicControl.getBalaneForPDA() มองเห็นและสั่งพิมพ์
     */
    private void markCloudOrderRowsAsPDA(String tableNo, List<String> rIndexList) {
        if (rIndexList == null || rIndexList.isEmpty()) {
            return;
        }
        StringBuilder in = new StringBuilder();
        for (int i = 0; i < rIndexList.size(); i++) {
            if (i > 0) {
                in.append(",");
            }
            in.append("'").append(rIndexList.get(i).replace("'", "''")).append("'");
        }
        mysqlConnect.open(this.getClass());
        try {
            String sql = "update balance set "
                    + "TranType='PDA', PDAPrintCheck='Y' "
                    + "where R_Table='" + tableNo + "' "
                    + "and R_Index in (" + in + ")";
            int n = mysqlConnect.executeUpdate(sql);
            AppLogUtil.info(BalanceControl.class, "mark PDA rows table=" + tableNo + " affected=" + n);
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    /**
     * อัปเดตสรุปยอดบนโต๊ะ + เปิดสถานะโต๊ะ (TOnAct='Y')
     * ใช้ยอดจาก payload ของ order เป็นหลัก (เหมือน print-2-kic-v2)
     */
    private int updateTableFileSummary(RabbitMQOrderBean orderBean, String tableNo) {
        mysqlConnect.open(this.getClass());
        try {
            String sql = "update tablefile set "
                    + "TItem='" + orderBean.getItemCount() + "', "
                    + "TAmount='" + orderBean.getTotalAmount() + "', "
                    + "NetTotal='" + orderBean.getTotalAmount() + "', "
                    + "TOnAct='Y', PrintChkBill='N', ChkBill='N' "
                    + "where Tcode='" + tableNo + "'";
            int n = mysqlConnect.executeUpdate(sql);
            if (n <= 0) {
                AppLogUtil.warn(BalanceControl.class,
                        "updateTableFileSummary: ไม่พบแถว tablefile Tcode=" + tableNo);
            }
            return n;
        } catch (Exception e) {
            AppLogUtil.log(BalanceControl.class, "error", e);
            return -1;
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    /** แยก specialInstructions (คั่นด้วย ',') เป็น R_Opt1..8 */
    private String[] getMenuOptions(String specialInstructions) {
        String[] options = {"", "", "", "", "", "", "", ""};
        if (specialInstructions == null || specialInstructions.trim().isEmpty()) {
            return options;
        }
        String[] opts = ThaiUtil.Unicode2ASCII(specialInstructions).split(",");
        int len = Math.min(opts.length, options.length);
        System.arraycopy(opts, 0, options, 0, len);
        return options;
    }

    /** dining option จาก food-ordering -> รหัส R_ETD ของ POS (E=ทานที่ร้าน, T=กลับบ้าน) */
    private String convertToETD(String diningOption) {
        if (diningOption == null) {
            return "E";
        }
        switch (diningOption.trim().toLowerCase()) {
            case "takeaway":
            case "take-away":
            case "takehome":
                return "T";
            case "dine-in":
            case "dinein":
            default:
                return "E";
        }
    }

    /** ทำให้รหัสโต๊ะเป็นตัวพิมพ์ใหญ่ถ้ามีตัวพิมพ์เล็กปน (ตาม CharactorCheck ของ print-2-kic-v2) */
    private String charEngCheck(String table) {
        if (table == null) {
            return null;
        }
        return table.matches(".*[a-z].*") ? table.toUpperCase() : table;
    }
}
