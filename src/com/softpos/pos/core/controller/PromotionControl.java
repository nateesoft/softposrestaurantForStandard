package com.softpos.pos.core.controller;

import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import com.softpos.pos.core.model.TempPromotion;
import com.softpos.util.ThaiUtil;
import com.softpos.pos.core.model.POSConfigSetup;
import com.softpos.pos.core.model.Promotion;
import com.softpos.pos.core.model.TPromotion3;
import com.softpos.pos.core.model.TPromotion5;
import com.softpos.pos.core.model.TPromotion4;
import com.softpos.pos.core.model.TPromotion2;
import com.softpos.pos.core.model.BalanceBean;
import com.softpos.pos.core.model.ProductBean;
import com.softpos.pos.core.model.ProtabBean;
import com.softpos.pos.core.model.TPromotionBean;
import com.softpos.connection.database.MySQLConnect;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import com.softpos.util.AppLogUtil;
import com.softpos.util.DateUtil;

public class PromotionControl {

    private final PosControl posControl;
    private final MySQLConnect mysqlConnect = new MySQLConnect();
    private final BalanceControl BalanceControl = AppContext.getBalanceControl();
    private final DiscountControl DiscountControl = AppContext.getDiscountControl();
    private final POSConfigSetup POSConfigSetup = new POSConfigSetup();

    public PromotionControl() {
        posControl = AppContext.getPosControl();
    }

    public void saveTempPromotion(TempPromotion bean) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "insert into temppromotion (TableNo,PrCode,PrType,PCode,PQty,PrTotalAmt,PrAmt) "
                    + "values('" + bean.getTableNo() + "','" + bean.getPrCode() + "','" + bean.getPrType() + "','"
                    + bean.getPCode() + "','" + bean.getPQty() + "','"
                    + bean.getPrTotalAmt() + "','" + bean.getPrAmt() + "')";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public ProtabBean getData(String proCode) {
        ProtabBean proTab = new ProtabBean();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "select * from protab where ProCode='" + proCode + "' limit 1";
            try (Statement stmt = mysqlConnect.getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    proTab.setProCode(rs.getString("ProCode"));
                    proTab.setProdesc(rs.getString("Prodesc"));
                    try {
                        proTab.setPDate1(rs.getDate("PDate1"));
                        proTab.setPDate2(rs.getDate("PDate2"));
                    } catch (SQLException e) {
                        
                    }
                    
                    proTab.setPStrDay(rs.getString("PStrDay"));
                    proTab.setPTime1S(rs.getString("PTime1S"));
                    proTab.setPTime1E(rs.getString("PTime1E"));
                    proTab.setPDisc1(rs.getInt("PDisc1"));
                    proTab.setPSPDisc1(rs.getFloat("PSPDisc1"));
                    proTab.setPTS1(rs.getString("PTS1"));
                    proTab.setPTime2S(rs.getString("PTime2S"));
                    proTab.setPTime2E(rs.getString("PTime2E"));
                    proTab.setPDisc2(rs.getInt("PDisc2"));
                    proTab.setPSPDisc2(rs.getFloat("PSPDisc2"));
                    proTab.setPTS2(rs.getString("PTS2"));
                    proTab.setPTime3S(rs.getString("PTime3S"));
                    proTab.setPTime3E(rs.getString("PTime3E"));
                    proTab.setPDisc3(rs.getInt("PDisc3"));
                    proTab.setPSPDisc3(rs.getFloat("PSPDisc3"));
                    proTab.setPTS3(rs.getString("PTS3"));
                    proTab.setPType(rs.getString("PType"));
                    proTab.setPSale1(rs.getInt("PSale1"));
                    proTab.setPFree1(rs.getInt("PFree1"));
                    proTab.setPSum1(rs.getInt("PSum1"));
                    proTab.setPDiscFree1(rs.getFloat("PDiscFree1"));
                    proTab.setPSale2(rs.getInt("PSale2"));
                    proTab.setPFree2(rs.getInt("PFree2"));
                    proTab.setPSum2(rs.getInt("PSum2"));
                    proTab.setPDiscFree2(rs.getFloat("PDiscFree2"));
                    proTab.setPSale3(rs.getInt("PSale3"));
                    proTab.setPFree3(rs.getInt("PFree3"));
                    proTab.setPSum3(rs.getInt("PSum3"));
                    proTab.setPDiscFree3(rs.getFloat("PDiscFree3"));
                    proTab.setPSale41(rs.getInt("PSale41"));
                    proTab.setPFree41(rs.getInt("PFree41"));
                    proTab.setPSale42(rs.getInt("PSale42"));
                    proTab.setPFree42(rs.getInt("PFree42"));
                    proTab.setPSale43(rs.getInt("PSale43"));
                    proTab.setPFree43(rs.getInt("PFree43"));
                    proTab.setPQty11(rs.getFloat("PQty11"));
                    proTab.setPQty12(rs.getFloat("PQty12"));
                    proTab.setPQty13(rs.getFloat("PQty13"));
                    proTab.setPQty14(rs.getFloat("PQty14"));
                    proTab.setPQDisc11(rs.getFloat("PQDisc11"));
                    proTab.setPQDisc12(rs.getFloat("PQDisc12"));
                    proTab.setPQDisc13(rs.getFloat("PQDisc13"));
                    proTab.setPQDisc14(rs.getFloat("PQDisc14"));
                    proTab.setPQBath11(rs.getFloat("PQBath11"));
                    proTab.setPQBath12(rs.getFloat("PQBath12"));
                    proTab.setPQBath13(rs.getFloat("PQBath13"));
                    proTab.setPQBath14(rs.getFloat("PQBath14"));
                    proTab.setPQty21(rs.getFloat("PQty21"));
                    proTab.setPQty22(rs.getFloat("PQty22"));
                    proTab.setPQty23(rs.getFloat("PQty23"));
                    proTab.setPQty24(rs.getFloat("PQty24"));
                    proTab.setPQDisc21(rs.getFloat("PQDisc21"));
                    proTab.setPQDisc22(rs.getFloat("PQDisc22"));
                    proTab.setPQDisc23(rs.getFloat("PQDisc23"));
                    proTab.setPQDisc24(rs.getFloat("PQDisc24"));
                    proTab.setPQBath21(rs.getFloat("PQBath21"));
                    proTab.setPQBath22(rs.getFloat("PQBath22"));
                    proTab.setPQBath23(rs.getFloat("PQBath23"));
                    proTab.setPQBath24(rs.getFloat("PQBath24"));
                    proTab.setPQty31(rs.getFloat("PQty31"));
                    proTab.setPQty32(rs.getFloat("PQty32"));
                    proTab.setPQty33(rs.getFloat("PQty33"));
                    proTab.setPQty34(rs.getFloat("PQty34"));
                    proTab.setPQDisc31(rs.getFloat("PQDisc31"));
                    proTab.setPQDisc32(rs.getFloat("PQDisc32"));
                    proTab.setPQDisc33(rs.getFloat("PQDisc33"));
                    proTab.setPQDisc34(rs.getFloat("PQDisc34"));
                    proTab.setPQBath31(rs.getFloat("PQBath31"));
                    proTab.setPQBath32(rs.getFloat("PQBath32"));
                    proTab.setPQBath33(rs.getFloat("PQBath33"));
                    proTab.setPQBath34(rs.getFloat("PQBath34"));
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }

        return proTab;
    }

    private ProtabBean getDataSql(String sql, MySQLConnect mysql) {
        ProtabBean proTab = new ProtabBean();
        try {
            try (Statement stmt = mysql.getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    proTab.setProCode(rs.getString("ProCode"));
                    proTab.setProdesc(ThaiUtil.ASCII2Unicode(rs.getString("Prodesc")));
                    try {
                        proTab.setPDate1(rs.getDate("PDate1"));
                        proTab.setPDate2(rs.getDate("PDate2"));
                    } catch (SQLException e) {
                        
                    }
                    
                    proTab.setPStrDay(rs.getString("PStrDay"));
                    proTab.setPTime1S(rs.getString("PTime1S"));
                    proTab.setPTime1E(rs.getString("PTime1E"));
                    proTab.setPDisc1(rs.getInt("PDisc1"));
                    proTab.setPSPDisc1(rs.getFloat("PSPDisc1"));
                    proTab.setPTS1(rs.getString("PTS1"));
                    proTab.setPTime2S(rs.getString("PTime2S"));
                    proTab.setPTime2E(rs.getString("PTime2E"));
                    proTab.setPDisc2(rs.getInt("PDisc2"));
                    proTab.setPSPDisc2(rs.getFloat("PSPDisc2"));
                    proTab.setPTS2(rs.getString("PTS2"));
                    proTab.setPTime3S(rs.getString("PTime3S"));
                    proTab.setPTime3E(rs.getString("PTime3E"));
                    proTab.setPDisc3(rs.getInt("PDisc3"));
                    proTab.setPSPDisc3(rs.getFloat("PSPDisc3"));
                    proTab.setPTS3(rs.getString("PTS3"));
                    proTab.setPType(rs.getString("PType"));
                    proTab.setPSale1(rs.getInt("PSale1"));
                    proTab.setPFree1(rs.getInt("PFree1"));
                    proTab.setPSum1(rs.getInt("PSum1"));
                    proTab.setPDiscFree1(rs.getFloat("PDiscFree1"));
                    proTab.setPSale2(rs.getInt("PSale2"));
                    proTab.setPFree2(rs.getInt("PFree2"));
                    proTab.setPSum2(rs.getInt("PSum2"));
                    proTab.setPDiscFree2(rs.getFloat("PDiscFree2"));
                    proTab.setPSale3(rs.getInt("PSale3"));
                    proTab.setPFree3(rs.getInt("PFree3"));
                    proTab.setPSum3(rs.getInt("PSum3"));
                    proTab.setPDiscFree3(rs.getFloat("PDiscFree3"));
                    proTab.setPSale41(rs.getInt("PSale41"));
                    proTab.setPFree41(rs.getInt("PFree41"));
                    proTab.setPSale42(rs.getInt("PSale42"));
                    proTab.setPFree42(rs.getInt("PFree42"));
                    proTab.setPSale43(rs.getInt("PSale43"));
                    proTab.setPFree43(rs.getInt("PFree43"));
                    proTab.setPQty11(rs.getFloat("PQty11"));
                    proTab.setPQty12(rs.getFloat("PQty12"));
                    proTab.setPQty13(rs.getFloat("PQty13"));
                    proTab.setPQty14(rs.getFloat("PQty14"));
                    proTab.setPQDisc11(rs.getFloat("PQDisc11"));
                    proTab.setPQDisc12(rs.getFloat("PQDisc12"));
                    proTab.setPQDisc13(rs.getFloat("PQDisc13"));
                    proTab.setPQDisc14(rs.getFloat("PQDisc14"));
                    proTab.setPQBath11(rs.getFloat("PQBath11"));
                    proTab.setPQBath12(rs.getFloat("PQBath12"));
                    proTab.setPQBath13(rs.getFloat("PQBath13"));
                    proTab.setPQBath14(rs.getFloat("PQBath14"));
                    proTab.setPQty21(rs.getFloat("PQty21"));
                    proTab.setPQty22(rs.getFloat("PQty22"));
                    proTab.setPQty23(rs.getFloat("PQty23"));
                    proTab.setPQty24(rs.getFloat("PQty24"));
                    proTab.setPQDisc21(rs.getFloat("PQDisc21"));
                    proTab.setPQDisc22(rs.getFloat("PQDisc22"));
                    proTab.setPQDisc23(rs.getFloat("PQDisc23"));
                    proTab.setPQDisc24(rs.getFloat("PQDisc24"));
                    proTab.setPQBath21(rs.getFloat("PQBath21"));
                    proTab.setPQBath22(rs.getFloat("PQBath22"));
                    proTab.setPQBath23(rs.getFloat("PQBath23"));
                    proTab.setPQBath24(rs.getFloat("PQBath24"));
                    proTab.setPQty31(rs.getFloat("PQty31"));
                    proTab.setPQty32(rs.getFloat("PQty32"));
                    proTab.setPQty33(rs.getFloat("PQty33"));
                    proTab.setPQty34(rs.getFloat("PQty34"));
                    proTab.setPQDisc31(rs.getFloat("PQDisc31"));
                    proTab.setPQDisc32(rs.getFloat("PQDisc32"));
                    proTab.setPQDisc33(rs.getFloat("PQDisc33"));
                    proTab.setPQDisc34(rs.getFloat("PQDisc34"));
                    proTab.setPQBath31(rs.getFloat("PQBath31"));
                    proTab.setPQBath32(rs.getFloat("PQBath32"));
                    proTab.setPQBath33(rs.getFloat("PQBath33"));
                    proTab.setPQBath34(rs.getFloat("PQBath34"));
                } else {
                    proTab = null;
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        }

        return proTab;
    }

    public void updatePromotion(String table) {
        clearPromotion(table);
        double R_PrAmt = 0;
        double TAmount = 0.00;
        double ProDiscAmt = 0.00;
        double NetTotal;

        ProductControl productControl = AppContext.getProductControl();
        ProductBean product;

        BalanceControl balanceControl = AppContext.getBalanceControl();
        List<BalanceBean> dataBean = balanceControl.getAllBalancePromotion(table);//Filter by Promotion and Discount = 'Y'
        String PCode;

        double R_Quan = 0.00;

        mysqlConnect.open(this.getClass());
        Set<String> mixDone = new HashSet<>();

        for (int i = 0; i <= dataBean.size() - 1; i++) {
            BalanceBean balance = (BalanceBean) dataBean.get(i);

            //ตรวจสอบสินค้าที่ Void ไปแล้ว
            if (balance.getR_Void().equals("V")) {
                continue;
            }

            PCode = balance.getR_PluCode();
            product = productControl.getProductByPCode(PCode);

            String temp_R_ETD = balance.getR_ETD();
            String temp_P_ProChkBySaleType = POSConfigSetup.Bean().getP_DiscChkBySaleType();

            if (posControl.getETDPW_Active(temp_R_ETD, temp_P_ProChkBySaleType)) {
                String E_Format_Date = DateUtil.GET_CURRENT_NAME_DAY();
                String sql = "select * from protab "
                        + "where ProCode='" + product.getPPromotion1() + "' "
                        + "and (PDate1<=curdate() and PDate2>=curdate()) "
                        + "and (PTime1S<=curtime() and PTime1E>=curtime()) "
                        + "and PStrDay like '%" + E_Format_Date + "%' "
                        + "and PTS1 like '%" + balance.getR_ETD() + "%' ";

                ProtabBean protab1 = getDataSql(sql, mysqlConnect);
                if (protab1 != null) {
                    try {
                        /*ให้อัพเดตข้อมูลใน balance เป็นเครื่องหมาย -P ก่อน หมายถึงเข้าข่ายโปรโมชัน */
                        String sqlUpdatePro;
                        Statement stmt1 = mysqlConnect.getConnection().createStatement();
                        int iUpdate;

                        //Sale Promotion Type 1
                        switch (protab1.getPType()) {
                            //Sale Promotion Type 2
                            case Promotion.PROMOTION_TYPE_1:
                                TAmount += balance.getR_Total();
                                //จำนวน % มากกว่า 0 % ให้คิดแบบเปอร์เซ็นต์
                                if (protab1.getPDisc1() > 0) {
                                    R_PrAmt = balance.getR_Total() * protab1.getPDisc1() / 100;
                                    protab1.setPSPDisc1(0);
                                } //ถ้าจำนวน % เป็น 0 ให้คิดแบบจำนวนบาท
                                else if (protab1.getPSPDisc1() > 0) {
                                    R_PrAmt = protab1.getPSPDisc1() * balance.getR_Quan();
                                    protab1.setPDisc1((int) (R_PrAmt / balance.getR_Total() * 100));
                                }
                                /*
                                ให้อัพเดตข้อมูลใน balance ที่คอลัมน์ R_PrCode, R_PrDisc, R_PrBath, R_PrChkType, R_QuanCanDisc, R_PrAmt
                                 */
                                sqlUpdatePro = "update balance set "
                                        + "R_PrCode='" + protab1.getProCode() + "',"
                                        + "R_PrDisc='" + protab1.getPDisc1() + "',"
                                        + "R_PrBath='0',"
                                        + "R_PrChkType='" + protab1.getPType() + "',"
                                        + "R_PrQuan='" + balance.getR_Quan() + "',"
                                        + "R_QuanCanDisc='0',"
                                        + "R_PrAmt='" + R_PrAmt + "' "
                                        + "where R_Table='" + balance.getR_Table() + "' "
                                        + "and R_PluCode='" + balance.getR_PluCode() + "' "
                                        + "and R_PrType='-P' "
                                        + "and R_Void <> 'V' "
                                        + "and R_PRDisc='0'";
                                iUpdate = stmt1.executeUpdate(sqlUpdatePro);
                                stmt1.close();
                                ProDiscAmt = Double.parseDouble(BalanceControl.GetDiscount(table).replace(",", ""));
                                if (iUpdate > 0) {
                                    //Update temp promotion
                                    TempPromotion temp = new TempPromotion();
                                    temp.setPCode(PCode);
                                    temp.setPQty(R_Quan);
                                    temp.setPrAmt(R_PrAmt);
                                    temp.setPrCode(balance.getR_PrCode());
                                    temp.setPrTotalAmt(ProDiscAmt);
                                    temp.setPrType(balance.getR_PrType());
                                    temp.setTableNo(table);

                                    saveTempPromotion(temp);
                                }
                                break;
                            case Promotion.PROMOTION_TYPE_2: {
                                // newly ordered items have an empty R_PrType: mark them as joining the promotion
                                mysqlConnect.executeUpdate("update balance set R_PrType='-P' "
                                        + "where R_Table='" + balance.getR_Table() + "' "
                                        + "and R_PluCode='" + balance.getR_PluCode() + "' "
                                        + "and R_PrType='' and R_Discount='Y' and R_Void <> 'V'");

                                // GET FROM Database
                                String sqlCheck = "select sum(R_Quan) R_Quan "
                                        + "from balance "
                                        + "where R_PluCode='" + balance.getR_PluCode() + "' "
                                        + "and R_Table='" + balance.getR_Table() + "' "
                                        + "and R_PrType='-P' "
                                        + "and R_Void <> 'V' ";
                                ResultSet rs;
                                double Total_Qty;
                                try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                                    rs = stmt.executeQuery(sqlCheck);
                                    Total_Qty = 0;
                                    if (rs.next()) {
                                        Total_Qty = rs.getDouble("R_Quan");
                                    }   rs.close();
                                }
                                // COMPUTER Function
                                int Total_Pro_Free = (protab1.getPSale1() + protab1.getPFree1());
                                // complete sets only, e.g. buy 2 get 1: 4 items = 1 set
                                int sets = Total_Pro_Free > 0 ? (int) (Total_Qty / Total_Pro_Free) : 0;
                                double Total_Rate = sets * Total_Pro_Free;
                                if (Total_Pro_Free > 0) {
                                    double Pr_Quan;

                                    //คำนวณหาถัวเฉลี่ย
                                    BigDecimal a100 = new BigDecimal(100);
                                    BigDecimal aPro = new BigDecimal(Total_Pro_Free);

                                    BigDecimal R_PrDisc = a100.divide(aPro, 6, 6);//ทศนิยม 6 ตำแหน่ง
                                    double R_PrDisc_Total = R_PrDisc.doubleValue();

                                    // Get data from database again
                                    sqlCheck = "select * from balance "
                                            + "where R_PluCode='" + balance.getR_PluCode() + "' "
                                            + "and R_Table='" + balance.getR_Table() + "' "
                                            + "and R_PrType='-P' "
                                            + "and R_Void <> 'V' "
                                            + "order by R_Index";
                                    try (Statement stmt2 = mysqlConnect.getConnection().createStatement()) {
                                        rs = stmt2.executeQuery(sqlCheck);
                                        
                                        double Customer_Buy_Quantity = 0;
                                        
                                        while (rs.next()) {
                                            double QuanCanDisc = rs.getInt("R_Quan");
                                            double Temp_QuanCanDisc = QuanCanDisc;
                                            Customer_Buy_Quantity += rs.getDouble("R_Quan");
                                            
                                            if (Customer_Buy_Quantity > Total_Rate) {
                                                Pr_Quan = (QuanCanDisc - (Customer_Buy_Quantity - Total_Rate));
                                                QuanCanDisc = QuanCanDisc - Pr_Quan;
                                            } else {
                                                Pr_Quan = QuanCanDisc;
                                                QuanCanDisc = 0;
                                            }
                                            
                                            // round the running total so that the rows add up to exactly the free items
                                            double unitDisc = balance.getR_Price() * protab1.getPFree1() / Total_Pro_Free;
                                            double usedBefore = Math.min(Customer_Buy_Quantity - Temp_QuanCanDisc, Total_Rate);
                                            double usedAfter = Math.min(Customer_Buy_Quantity, Total_Rate);
                                            R_PrAmt = (Math.round(unitDisc * usedAfter * 100) - Math.round(unitDisc * usedBefore * 100)) / 100.0;
                                            if (R_PrAmt <= 0) {
                                                R_PrDisc_Total = 0;
                                                R_PrAmt = 0;
                                                Pr_Quan = 0;
                                                QuanCanDisc = Temp_QuanCanDisc;
                                            }
                                            
                                            ProDiscAmt += R_PrAmt;
                                            TAmount += rs.getDouble("R_Total");
                                            
                                            sqlUpdatePro = "update balance set "
                                                    + "R_PrDisc='" + R_PrDisc_Total + "',"
                                                    + "R_PrQuan='" + Pr_Quan + "',"
                                                    + "R_PrBath='0',"
                                                    + "R_PrCode='" + protab1.getProCode() + "',"
                                                    + "R_PrChkType='" + protab1.getPType() + "',"
                                                    + "R_QuanCanDisc='" + QuanCanDisc + "',"
                                                    + "R_PrAmt='" + R_PrAmt + "' "
                                                    + "where R_Table='" + rs.getString("R_Table") + "' "
                                                    + "and R_PluCode='" + rs.getString("R_PluCode") + "' "
                                                    + "and R_Index='" + rs.getString("R_Index") + "' "
                                                    + "and R_PrType='-P' "
                                                    + "and R_Void <> 'V' ";
                                            try (Statement stmt3 = mysqlConnect.getConnection().createStatement()) {
                                                stmt3.executeUpdate(sqlUpdatePro);
                                            }
                                        }
                                        
                                        TPromotion2 bean = new TPromotion2();
                                        bean.setTCode(balance.getR_Table());
                                        bean.setPCode(PCode);
                                        bean.setProCode(protab1.getProCode());
                                        bean.setPQuan(Total_Qty);
                                        bean.setPPrice(balance.getR_Price());
                                        bean.setMacNo(balance.getMacno());
                                        
                                        saveTPromotion2(bean);
                                        
                                        rs.close();
                                    }
                                }
                                break;
                            } //END TYPE 2
                            case Promotion.PROMOTION_TYPE_3:
                            case Promotion.PROMOTION_TYPE_4:
                                // mixed products: calculated once per promotion, not once per product
                                if (mixDone.add(protab1.getProCode())) {
                                    applyMixPromotion(table, protab1, balance.getMacno());
                                }
                                break;
                            case Promotion.PROMOTION_TYPE_5: {
                                // GET FROM Database
                                String sqlCheck = "select sum(R_Quan) R_Quan, sum(R_Total) R_Total "
                                        + "from balance "
                                        + "where R_Table='" + balance.getR_Table() + "' "
                                        + "and R_PrCode='" + protab1.getProCode() + "' "
                                        + "and R_Void <> 'V' ";
                                ResultSet rs;
                                double Sum_Total_Qty;
                                double Sum_Total_Price;
                                try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                                    rs = stmt.executeQuery(sqlCheck);
                                    Sum_Total_Qty = 0;
                                    Sum_Total_Price = 0;
                                    if (rs.next()) {
                                        Sum_Total_Qty = rs.getDouble("R_Quan");
                                        Sum_Total_Price = rs.getInt("R_Total");
                                        
                                        TAmount = Sum_Total_Price;
                                    }   rs.close();
                                }
                                // COMPUTER Function
                                double[] Pro_Qty = {protab1.getPQty14(), protab1.getPQty13(), protab1.getPQty12(), protab1.getPQty11()};//จำนวนรายการที่ซื้อครบตามโปรโมชัน เช่น ครบ 5 รายการ
                                double[] Pro_Disc = {protab1.getPQDisc14(), protab1.getPQDisc13(), protab1.getPQDisc12(), protab1.getPQDisc11()};//จำนวนเปอร์เซ็นต์การลด เช่น 1%, 5%, 10%
                                double[] Pro_Baht = {protab1.getPQBath14(), protab1.getPQBath13(), protab1.getPQBath12(), protab1.getPQBath11()};//จำนวนเงินที่ลด เช่น 20.00 บาท                            
                                double Total_Disc_Amt = 0;
                                for (int id = 0; id < Pro_Qty.length; id++) {
                                    if (Pro_Disc[id] > 0) {
                                        Total_Disc_Amt = Sum_Total_Price * Pro_Disc[id] / 100;

                                    } else if (Pro_Disc[id] == 0 && Pro_Baht[id] > 0) {
                                        Total_Disc_Amt = Pro_Baht[id];
                                    }

                                    //ตรวจสอบการปัดขึ้นลงทศนิยม
                                    Total_Disc_Amt = DiscountControl.getDouble(Total_Disc_Amt);

                                    if (Sum_Total_Qty >= Pro_Qty[id]) {
                                        ProDiscAmt = Total_Disc_Amt;
                                        double Pr_Quan;

                                        //คำนวณหาถัวเฉลี่ย
                                        BigDecimal aSum_Total_Price = new BigDecimal(Sum_Total_Price);
                                        BigDecimal aTotal_Disc_Amt = new BigDecimal(Total_Disc_Amt * 100);

                                        //R_PrDisc = ส่วนลด/ยอดเงินที่ซื้อทุกรายการ*100
                                        BigDecimal R_PrDisc6 = aTotal_Disc_Amt.divide(aSum_Total_Price, 6, 6);//ทศนิยม 6 ตำแหน่ง
                                        double R_PrDisc = R_PrDisc6.doubleValue();

                                        // Get data from database again
                                        sqlCheck = "select * from balance "
                                                + "where R_Table='" + balance.getR_Table() + "' "
                                                + "and R_PrCode='" + protab1.getProCode() + "' "
                                                + "and R_Void <> 'V' "
                                                + "order by R_Index";//เรียงลำดับแบบย้อนหลัง 6,5,4,3,2,1 (ปกติจะเป็น 1,2,3,4,5,6)
                                        try (Statement stmt2 = mysqlConnect.getConnection().createStatement()) {
                                            rs = stmt2.executeQuery(sqlCheck);
                                            
                                            double Customer_Buy_Quantity = 0;
                                            while (rs.next()) {
                                                double QuanCanDisc = rs.getDouble("R_Quan");
                                                double Temp_QuanCanDisc = QuanCanDisc;
                                                double R_Total = rs.getDouble("R_Total");
                                                Customer_Buy_Quantity += rs.getDouble("R_Quan");
                                                
                                                if (Customer_Buy_Quantity > Pro_Qty[id]) {
                                                    Pr_Quan = (QuanCanDisc - (Customer_Buy_Quantity - Pro_Qty[id]));
                                                    QuanCanDisc = QuanCanDisc - Pr_Quan;
                                                } else {
                                                    Pr_Quan = QuanCanDisc;
                                                    QuanCanDisc = 0;
                                                }
                                                
                                                //R_PrAmt = (R_PrDisc*R_Total)/100
                                                R_PrAmt = R_PrDisc * R_Total / 100;
                                                if (R_PrAmt <= 0) {
                                                    R_PrDisc = 0;
                                                    R_PrAmt = 0;
                                                    Pr_Quan = 0;
                                                    QuanCanDisc = Temp_QuanCanDisc;
                                                }
                                                
                                                String R_Index = rs.getString("R_Index");
                                                String R_Table = rs.getString("R_Table");
                                                
                                                sqlUpdatePro = "update balance set "
                                                        + "R_PrDisc='" + R_PrDisc + "',"
                                                        + "R_PrQuan='" + Pr_Quan + "',"
                                                        + "R_PrBath='0',"
                                                        + "R_PrChkType='" + protab1.getPType() + "',"
                                                        + "R_QuanCanDisc='" + QuanCanDisc + "',"
                                                        + "R_PrAmt='" + R_PrAmt + "' "
                                                        + "where R_Table='" + R_Table + "' "
                                                        + "and R_Index='" + R_Index + "' "
                                                        + "and R_PrType='-P' "
                                                        + "and R_PrCode='" + rs.getString("R_PrCode") + "' "
                                                        + "and R_Void <> 'V' ";
                                                try (Statement stmt3 = mysqlConnect.getConnection().createStatement()) {
                                                    stmt3.executeUpdate(sqlUpdatePro);
                                                }
                                            }
                                            TPromotion5 bean = new TPromotion5();
                                            bean.setTCode(balance.getR_Table());
                                            bean.setPCode(balance.getR_PluCode());
                                            bean.setProCode(balance.getR_PrCode());
                                            bean.setPQuan(balance.getR_Quan());
                                            bean.setPPrice(balance.getR_Price());
                                            bean.setMacNo(balance.getMacno());
                                            
                                            saveTPromotion5(bean);
                                            
                                            rs.close();
                                        }

                                        break;
                                    }

                                }
                                break;
                            } //END TYPE 5
                            default:
                                break;
                        }

                    } catch (NumberFormatException | SQLException e) {
                        AppLogUtil.log(PromotionControl.class, "error", e);
                    }
                }
            }

        }// END LOOP ALL BALANCE

        try {
            String sqlTotal = "select sum(R_Price*R_Quan) TAmount,sum(R_PRAmt) R_PRAmt "
                    + "from balance "
                    + "where r_table='" + table + "' and r_void<>'V';";
            try (Statement stmt = mysqlConnect.getConnection().createStatement(); ResultSet rsTotal = stmt.executeQuery(sqlTotal)) {
                if (rsTotal.next()) {
                    TAmount = rsTotal.getDouble("TAmount");
                    ProDiscAmt = rsTotal.getDouble("R_PRAmt");
                }
            }

            NetTotal = TAmount - ProDiscAmt;

            //update tablefile
            String updateTableFile = "update tablefile set "
                    + "TAmount = '" + TAmount + "',"
                    + "ProDiscAmt = '" + ProDiscAmt + "',"
                    + "NetTotal = '" + NetTotal + "' "
                    + "where TCode='" + table + "'";
            try (Statement stmt1 = mysqlConnect.getConnection().createStatement()) {
                stmt1.executeUpdate(updateTableFile);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void saveTPromotion(TPromotionBean bean) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        String sqlGetProtype = "";
        try {
            sqlGetProtype = "select ptype from protab where procode='" + bean.getPrCode() + "' limit 1;";
            try (Statement stmtGetPro = mysqlConnect.getConnection().createStatement(); ResultSet rs = stmtGetPro.executeQuery(sqlGetProtype)) {
                if (rs.next()) {
                    bean.setPrType(rs.getString("ptype"));
                }
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error" + sqlGetProtype, e);
        }
        String sql = "";
        try {

            sql = "insert into t_promotion "
                    + "(R_Index,R_RefNo,Terminal,Cashier,PrCode,PrType,PCode,PDisc,PDiscBath,PPrice,PQty,PrTotalAmt,PrAmt,Flage) "
                    + "values('" + bean.getR_Index() + "','" + bean.getR_RefNo() + "','" + bean.getTerminal() + "','" + bean.getCashier()
                    + "','" + bean.getPrCode() + "','" + bean.getPrType() + "','" + bean.getPCode() + "','" + bean.getPDisc() + "','" + bean.getPDiscBath()
                    + "','" + bean.getPPrice() + "','" + bean.getPQty() + "','" + bean.getPrTotalAmt() + "','" + bean.getPrAmt() + "','" + bean.getFlage() + "')";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error" + sql, e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void saveTPromotion2(TPromotion2 bean) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "insert into tpromotion2 "
                    + "(TCode,PCode,ProCode,PQuan,PPrice,MacNo) "
                    + "values('" + bean.getTCode() + "','" + bean.getPCode() + "','" + bean.getProCode() + "','"
                    + bean.getPQuan() + "','" + bean.getPPrice() + "','" + bean.getMacNo() + "')";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void clearTPromotion2(String table) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate("delete from tpromotion2 where TCode='" + table + "'");
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void saveTPromotion3(TPromotion3 bean) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "insert into tpromotion3 "
                    + "(R_Index,TCode,PCode,ProCode,PQuan,PPrice,MacNo) "
                    + "values('" + bean.getR_Index() + "','" + bean.getTCode() + "','" + bean.getPCode() + "','"
                    + bean.getProCode() + "','" + bean.getPQuan() + "','" + bean.getPPrice() + "','" + bean.getMacNo() + "')";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void clearTPromotion3(String table) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "delete from tpromotion3 where TCode='" + table + "'";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void saveTPromotion4(TPromotion4 bean) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "insert into tpromotion4 "
                    + "(R_Index,TCode,PCode,ProCode,PQuan,PPrice,MacNo) "
                    + "values('" + bean.getR_Index() + "','" + bean.getTCode() + "','" + bean.getPCode() + "','"
                    + bean.getProCode() + "','" + bean.getPQuan() + "','" + bean.getPPrice() + "','" + bean.getMacNo() + "')";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    public void clearTPromotion4(String table) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "delete from tpromotion4 where TCode='" + table + "'";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

    /**
     * Type 3: every PSum1 items with the same price, any product code, get
     * PDiscFree1 baht off; no limit per bill.
     *
     * Type 4: buy PSale41 get PFree41, i.e. any PSale41 + PFree41 items, any
     * product code and price, make the PFree41
     * cheapest of them free; only once per bill.
     */
    private void applyMixPromotion(String table, ProtabBean protab, String macNo) throws SQLException {
        String proCode = protab.getProCode();
        String type = protab.getPType();

        // mark the items that join and clear the previous result
        mysqlConnect.executeUpdate("update balance b, product p, protab t set "
                + "b.R_PrType='-P', b.R_PrCode=t.ProCode, b.R_PrChkType='', "
                + "b.R_PrQuan=0, b.R_PrDisc=0, b.R_PrBath=0, b.R_PrAmt=0, b.R_QuanCanDisc=b.R_Quan "
                + "where b.R_Table='" + table + "' and b.R_PluCode=p.PCode "
                + "and p.PPromotion1=t.ProCode and t.ProCode='" + proCode + "' "
                + "and instr(t.PTS1, b.R_ETD)>0 "
                + "and b.R_Discount='Y' and b.R_PrType in ('','-P') and b.R_Void<>'V'");

        List<String> indexes = new ArrayList<>();
        List<String> codes = new ArrayList<>();
        List<Double> quans = new ArrayList<>();
        List<Double> prices = new ArrayList<>();
        String sql = "select R_Index,R_PluCode,R_Quan,R_Price from balance "
                + "where R_Table='" + table + "' and R_PrType='-P' and R_PrCode='" + proCode + "' "
                + "and R_Void<>'V' order by R_Price,R_Index";
        try (Statement stmt = mysqlConnect.getConnection().createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                indexes.add(rs.getString("R_Index"));
                codes.add(rs.getString("R_PluCode"));
                quans.add(rs.getDouble("R_Quan"));
                prices.add(rs.getDouble("R_Price"));
            }
        }

        boolean samePrice = Promotion.PROMOTION_TYPE_3.equals(type);
        double[] usedQuan = new double[indexes.size()];
        double[] amount = new double[indexes.size()];

        if (samePrice) {
            int need = Math.max(protab.getPSum1(), 1);
            int start = 0;
            while (start < indexes.size()) {
                // rows are sorted by price: [start, end) is one price
                int end = start;
                double total = 0;
                while (end < indexes.size() && prices.get(end).equals(prices.get(start))) {
                    total += quans.get(end++);
                }
                double joined = Math.floor(total / need) * need;
                double unitDisc = Math.min(protab.getPDiscFree1() / need, prices.get(start));
                double done = 0;
                for (int i = start; i < end; i++) {
                    usedQuan[i] = Math.min(quans.get(i), joined - done);
                    // round the running total so the rows add up exactly
                    amount[i] = (Math.round(unitDisc * (done + usedQuan[i]) * 100)
                            - Math.round(unitDisc * done * 100)) / 100.0;
                    done += usedQuan[i];
                }
                start = end;
            }
        } else {
            double total = 0;
            for (double q : quans) {
                total += q;
            }
            int need = protab.getPSale41() + protab.getPFree41();
            double free = protab.getPSale41() > 0 && total >= need ? protab.getPFree41() : 0;
            for (int i = 0; i < indexes.size(); i++) {
                usedQuan[i] = Math.min(quans.get(i), free);
                amount[i] = prices.get(i) * usedQuan[i];
                free -= usedQuan[i];
            }
        }

        for (int i = 0; i < indexes.size(); i++) {
            if (usedQuan[i] > 0) {
                mysqlConnect.executeUpdate("update balance set "
                        + "R_PrChkType='" + type + "', "
                        + "R_PrQuan='" + usedQuan[i] + "', "
                        + "R_PrDisc='" + (amount[i] * 100 / (prices.get(i) * quans.get(i))) + "', "
                        + "R_PrAmt='" + amount[i] + "', "
                        + "R_QuanCanDisc='" + (quans.get(i) - usedQuan[i]) + "' "
                        + "where R_Table='" + table + "' and R_Index='" + indexes.get(i) + "'");
            }

            if (samePrice && usedQuan[i] > 0) {
                TPromotion3 bean = new TPromotion3();
                bean.setR_Index(indexes.get(i));
                bean.setTCode(table);
                bean.setPCode(codes.get(i));
                bean.setProCode(proCode);
                bean.setPQuan(usedQuan[i]);
                bean.setPPrice(prices.get(i));
                bean.setMacNo(macNo);
                saveTPromotion3(bean);
            } else if (!samePrice) {
                TPromotion4 bean = new TPromotion4();
                bean.setR_Index(indexes.get(i));
                bean.setTCode(table);
                bean.setPCode(codes.get(i));
                bean.setProCode(proCode);
                bean.setPQuan(usedQuan[i]);
                bean.setPPrice(prices.get(i));
                bean.setMacNo(macNo);
                saveTPromotion4(bean);
            }
        }
    }

    private void clearPromotion(String table) {
        clearTPromotion2(table);
        clearTPromotion3(table);
        clearTPromotion4(table);
    }

    public void saveTPromotion5(TPromotion5 bean) {
        // own connection: these run while updatePromotion() is still using the shared one
        MySQLConnect mysqlConnect = new MySQLConnect();
        mysqlConnect.open(this.getClass());
        try {
            String sql = "insert into tpromotion5 (TCode,PCode,ProCode,PQuan,PPrice,MacNo) "
                    + "values('" + bean.getTCode() + "','" + bean.getPCode() + "','"
                    + bean.getProCode() + "','" + bean.getPQuan() + "','"
                    + bean.getPPrice() + "','" + bean.getMacNo() + "')";
            try (Statement stmt = mysqlConnect.getConnection().createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            AppLogUtil.log(PromotionControl.class, "error", e);
        } finally {
            mysqlConnect.closeConnection(this.getClass());
        }
    }

}
