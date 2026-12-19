package com.softpos.main.payment.view;

import com.softpos.connection.database.MySQLConnect;
import com.softpos.pos.core.controller.AppContext;
import com.softpos.main.pos.view.DiscountDialog;
import com.softpos.pos.core.controller.BalanceControl;
import com.softpos.pos.core.controller.BillControl;
import com.softpos.pos.core.controller.BranchControl;
import com.softpos.pos.core.controller.MemmaterControl;
import com.softpos.pos.core.model.POSConfigSetup;
import com.softpos.pos.core.model.POSHWSetup;
import com.softpos.printer.control.PPrint;
import com.softpos.pos.core.controller.PUtility;
import com.softpos.pos.core.controller.PosControl;
import com.softpos.constants.PublicVar;
import com.softpos.main.program.AddNewArCustomer;
import com.softpos.main.pos.view.MemberDialog;
import com.softpos.pos.core.controller.PaymentControl;
import com.softpos.pos.core.controller.MainSaleControl;
import com.softpos.pos.core.controller.TableFileControl;
import com.softpos.main.floorplan.view.AdvertisingScreen;
import com.softpos.main.pos.view.MainSale;
import com.softpos.queue.QueueMonitor;
import com.softpos.queue.QueueService;
import com.softpos.main.floorplan.view.SaleInfoPanel;
import com.softpos.pos.core.model.AccrBean;
import com.softpos.pos.core.model.BalanceBean;
import com.softpos.pos.core.model.BillNoBean;
import com.softpos.pos.core.model.BranchBean;
import com.softpos.pos.core.model.CustFileBean;
import com.softpos.pos.core.model.DiscountBean;
import com.softpos.pos.core.model.MemberBean;
import com.softpos.pos.core.model.TableFileBean;
import java.awt.Color;
import java.awt.HeadlessException;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import com.softpos.printer.control.PrintSimpleForm;
import com.softpos.e2e.TestEventBus;
import com.softpos.util.AppLogUtil;
import com.softpos.util.JTableUtility;
import com.softpos.util.LoadingOverlay;
import com.softpos.util.MSG;
import com.softpos.util.NumberUtil;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;

public class PaymentDialog extends javax.swing.JDialog {

    public String tableNo;
    private TableFileBean tBean;
    private DefaultTableModel model;
    private DecimalFormat dec = new DecimalFormat("#,##0.00");
    private DecimalFormat intFM = new DecimalFormat("#,##0");
    private DiscountBean discBean = new DiscountBean();
    private MemberBean memberBean;
    private double CreditCharge = 0.00;
    private double originalGrandTotal = 0;
    private java.util.List<SaleInfoPanel.Item> orderItems = new java.util.ArrayList<>();
    private POSConfigSetup CONFIG;
    private PaymentControl checkBillControl = AppContext.getCheckBillController();
    private final MySQLConnect mysqlConnect = new MySQLConnect();
    private final BranchControl BranchControl = AppContext.getBranchControl();
    private final BalanceControl BalanceControl = AppContext.getBalanceControl();
    private final PUtility PUtility = new PUtility();
    private final MemmaterControl MemmaterController = AppContext.getMemmaterController();

    private final POSHWSetup POSHWSetup = new POSHWSetup();
    private final POSConfigSetup POSConfigSetup = new POSConfigSetup();
    private final PosControl PosControl = AppContext.getPosControl();

    public PaymentDialog(java.awt.Dialog parent, boolean modal, String tableNo, MemberBean memberBean, String member1, String member2) {
        super(parent, modal);
        initComponents();

        // Pure UI setup
        DecimalFormat scoreFmt = new DecimalFormat("##0");
        lblTableNo.setText(tableNo);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds(0, 0, screen.width, screen.height);
        expandRightSide();
        setupExitKeys();

        PublicVar.temp_table = tableNo;
        this.memberBean = memberBean;
        this.tableNo = tableNo;

        if (memberBean != null) {
            txtMember1.setText(memberBean.getMember_NameThai());
            txtMember2.setText("แต้มสะสม" + scoreFmt.format(memberBean.getMember_TotalScore()));
        } else {
            txtMember1.setText("ค้นหาสมาชิก");
            txtMember2.setText("แต้มสะสม 0 แต้ม");
        }

        jLabel9.setVisible(false);
        jLabel11.setVisible(false);
        jLabel5.setVisible(true);
        jLabel10.setVisible(false);
        txtSubTotal.setVisible(true);
        txtTotalService.setVisible(true);
        jPanelDiscount.setVisible(true);
        lbCreditMoney.setVisible(false);
        lbCreditAmt.setVisible(false);
        jPanel3.setVisible(false);
        bntPrintCheckBill.setVisible(false);

        LoadingOverlay.show(this, "กำลังคำนวณยอดบิล...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                BalanceControl.updateProSerTable(tableNo, memberBean);
                return null;
            }

            @Override
            protected void done() {
                LoadingOverlay.hide(PaymentDialog.this);
                try {
                    get();
                    initTable();
                } catch (InterruptedException | ExecutionException ex) {
                    AppLogUtil.log(PaymentDialog.class, "error", ex);
                }
            }
        }.execute();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel6 = new javax.swing.JPanel();
        jPanelDiscount = new javax.swing.JPanel();
        txtTotalService = new javax.swing.JTextField();
        txtPromotion = new javax.swing.JTextField();
        txtItemDisc = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtSubTotal = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        bntPrintCheckBill = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblShowBalance = new javax.swing.JTable();
        txtBillNo = new javax.swing.JTextField();
        jPanel22 = new javax.swing.JPanel();
        lbAddMoney = new javax.swing.JLabel();
        txtTotalCash = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        Digital_Msg = new javax.swing.JLabel();
        txtTotalAmount = new javax.swing.JLabel();
        lblTableNo = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        txtCashAmount = new javax.swing.JTextField();
        bntCash = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        txtCreditName = new javax.swing.JTextField();
        txtCreditTrackNo = new javax.swing.JTextField();
        txtCreditAmount = new javax.swing.JTextField();
        txtCreditNo = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        btnCredit = new javax.swing.JButton();
        btnDiscountAll = new javax.swing.JButton();
        txtDiscountAmount = new javax.swing.JTextField();
        jPanelMember = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        txtMember1 = new javax.swing.JTextField();
        txtMember2 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        lbArName = new javax.swing.JLabel();
        panelNumber = new javax.swing.JPanel();
        btn1000 = new javax.swing.JButton();
        btn500 = new javax.swing.JButton();
        btn100 = new javax.swing.JButton();
        btn50 = new javax.swing.JButton();
        btn7 = new javax.swing.JButton();
        btn8 = new javax.swing.JButton();
        btn9 = new javax.swing.JButton();
        btn20 = new javax.swing.JButton();
        btn4 = new javax.swing.JButton();
        btn5 = new javax.swing.JButton();
        btn6 = new javax.swing.JButton();
        btnCLR = new javax.swing.JButton();
        btn1 = new javax.swing.JButton();
        btn2 = new javax.swing.JButton();
        btn3 = new javax.swing.JButton();
        btnExit = new javax.swing.JButton();
        btn0 = new javax.swing.JButton();
        btnDot = new javax.swing.JButton();
        btnAR = new javax.swing.JButton();
        btnAccept = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        btnGiftVoucher = new javax.swing.JButton();
        txtGiftVoucherAmount = new javax.swing.JTextField();
        txtEntertainAmount = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        btnCredit1 = new javax.swing.JButton();
        txtArCode = new javax.swing.JTextField();
        txtArAmount = new javax.swing.JTextField();
        bntEarnest = new javax.swing.JButton();
        txtReturnMoneyAmount = new javax.swing.JTextField();
        bntPrintCheckBill1 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        lbCredit = new javax.swing.JLabel();
        lbCreditMoney = new javax.swing.JLabel();
        lbCreditAmt = new javax.swing.JLabel();
        bntPrintCheckBill2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("การรับชำระเงิน (Payment Form)");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jPanelDiscount.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanelDiscount.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTotalService.setEditable(false);
        txtTotalService.setBackground(new java.awt.Color(204, 255, 255));
        txtTotalService.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtTotalService.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtTotalService.setText("0.00");
        txtTotalService.setDisabledTextColor(java.awt.Color.black);
        txtTotalService.setEnabled(false);
        txtTotalService.setRequestFocusEnabled(false);
        jPanelDiscount.add(txtTotalService, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 30, 88, 30));

        txtPromotion.setEditable(false);
        txtPromotion.setBackground(new java.awt.Color(204, 255, 255));
        txtPromotion.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtPromotion.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtPromotion.setText("0.00");
        txtPromotion.setDisabledTextColor(java.awt.Color.black);
        txtPromotion.setEnabled(false);
        txtPromotion.setRequestFocusEnabled(false);
        jPanelDiscount.add(txtPromotion, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 30, 89, 30));

        txtItemDisc.setEditable(false);
        txtItemDisc.setBackground(new java.awt.Color(204, 255, 255));
        txtItemDisc.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtItemDisc.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtItemDisc.setText("0.00");
        txtItemDisc.setDisabledTextColor(java.awt.Color.black);
        txtItemDisc.setEnabled(false);
        txtItemDisc.setRequestFocusEnabled(false);
        jPanelDiscount.add(txtItemDisc, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 88, 30));

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("ส่วนลดรายการ");
        jPanelDiscount.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 88, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("ส่วนลดโปรโมชั่น");
        jPanelDiscount.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 10, -1, -1));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("ค่าบริการ");
        jPanelDiscount.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 88, -1));

        txtSubTotal.setEditable(false);
        txtSubTotal.setBackground(new java.awt.Color(204, 255, 255));
        txtSubTotal.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtSubTotal.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtSubTotal.setText("0.00");
        txtSubTotal.setDisabledTextColor(java.awt.Color.black);
        txtSubTotal.setEnabled(false);
        txtSubTotal.setRequestFocusEnabled(false);
        jPanelDiscount.add(txtSubTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 30, 88, 30));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("ส่วนลดท้ายบิล");
        jPanelDiscount.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 10, 88, -1));

        bntPrintCheckBill.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        bntPrintCheckBill.setText("F8 พิมพ์ตรวจสอบ");
        bntPrintCheckBill.setFocusable(false);
        bntPrintCheckBill.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bntPrintCheckBill.setRequestFocusEnabled(false);
        bntPrintCheckBill.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bntPrintCheckBillActionPerformed(evt);
            }
        });

        tblShowBalance.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tblShowBalance.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Code", "Product Name", "Quantity", "Price", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblShowBalance.setRequestFocusEnabled(false);
        jScrollPane1.setViewportView(tblShowBalance);
        if (tblShowBalance.getColumnModel().getColumnCount() > 0) {
            tblShowBalance.getColumnModel().getColumn(0).setPreferredWidth(50);
            tblShowBalance.getColumnModel().getColumn(1).setPreferredWidth(200);
        }

        txtBillNo.setEditable(false);
        txtBillNo.setBackground(new java.awt.Color(255, 255, 255));
        txtBillNo.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtBillNo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtBillNo.setFocusable(false);
        txtBillNo.setRequestFocusEnabled(false);

        jPanel22.setBackground(new java.awt.Color(0, 102, 255));
        jPanel22.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel22.setRequestFocusEnabled(false);

        lbAddMoney.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lbAddMoney.setForeground(new java.awt.Color(255, 255, 255));
        lbAddMoney.setText("มูลค่าสินค้ารวม (Total Amount)");
        lbAddMoney.setRequestFocusEnabled(false);
        lbAddMoney.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        txtTotalCash.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtTotalCash.setForeground(new java.awt.Color(255, 255, 0));
        txtTotalCash.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtTotalCash.setText("0.00");
        txtTotalCash.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        txtTotalCash.setRequestFocusEnabled(false);

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addComponent(lbAddMoney)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotalCash, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lbAddMoney, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(txtTotalCash, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel21.setBackground(new java.awt.Color(0, 0, 0));
        jPanel21.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        Digital_Msg.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        Digital_Msg.setForeground(new java.awt.Color(255, 255, 255));
        Digital_Msg.setText("จำนวนเงิน :");
        Digital_Msg.setVerticalTextPosition(javax.swing.SwingConstants.TOP);

        txtTotalAmount.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        txtTotalAmount.setForeground(new java.awt.Color(255, 255, 0));
        txtTotalAmount.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        txtTotalAmount.setText("0.00");
        txtTotalAmount.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

        lblTableNo.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        lblTableNo.setForeground(new java.awt.Color(255, 255, 255));
        lblTableNo.setText("jLabel13");

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTableNo, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Digital_Msg)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTotalAmount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(txtTotalAmount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel21Layout.createSequentialGroup()
                .addGroup(jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel21Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblTableNo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel21Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(Digital_Msg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));

        txtCashAmount.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        txtCashAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCashAmount.setText("0.00");
        txtCashAmount.setFocusable(false);
        txtCashAmount.setMinimumSize(new java.awt.Dimension(170, 35));
        txtCashAmount.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCashAmountKeyPressed(evt);
            }
        });

        bntCash.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        bntCash.setText("เงินสด");
        bntCash.setFocusable(false);
        bntCash.setRequestFocusEnabled(false);
        bntCash.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bntCashActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(bntCash, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtCashAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 383, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCashAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bntCash, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        txtCreditName.setEditable(false);
        txtCreditName.setBackground(new java.awt.Color(255, 255, 255));
        txtCreditName.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtCreditName.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCreditName.setFocusable(false);

        txtCreditTrackNo.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtCreditTrackNo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCreditTrackNo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCreditTrackNoFocusGained(evt);
            }
        });
        txtCreditTrackNo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtCreditTrackNoMouseClicked(evt);
            }
        });
        txtCreditTrackNo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCreditTrackNoActionPerformed(evt);
            }
        });
        txtCreditTrackNo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCreditTrackNoKeyPressed(evt);
            }
        });

        txtCreditAmount.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtCreditAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtCreditAmount.setText("0.00");
        txtCreditAmount.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCreditAmountFocusGained(evt);
            }
        });
        txtCreditAmount.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtCreditAmountMouseClicked(evt);
            }
        });
        txtCreditAmount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCreditAmountActionPerformed(evt);
            }
        });
        txtCreditAmount.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCreditAmountKeyPressed(evt);
            }
        });

        txtCreditNo.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtCreditNo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtCreditNo.setFocusable(false);
        txtCreditNo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                txtCreditNoFocusGained(evt);
            }
        });
        txtCreditNo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCreditNoKeyPressed(evt);
            }
        });

        jPanel5.setBackground(new java.awt.Color(51, 51, 51));
        jPanel5.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel1.setBackground(new java.awt.Color(153, 255, 204));
        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Credit Card NO.");

        jLabel2.setBackground(new java.awt.Color(153, 255, 204));
        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Trace NO");

        jLabel8.setBackground(new java.awt.Color(153, 255, 204));
        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("จำนวนเงิน");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(44, 44, 44)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 188, Short.MAX_VALUE)
                .addComponent(jLabel8)
                .addGap(45, 45, 45))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel1)
                .addComponent(jLabel2)
                .addComponent(jLabel8))
        );

        btnCredit.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnCredit.setText("บัตรเครดิต (Credit Card)");
        btnCredit.setFocusable(false);
        btnCredit.setRequestFocusEnabled(false);
        btnCredit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreditActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(txtCreditNo, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCreditTrackNo, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCreditAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnCredit)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCreditName, javax.swing.GroupLayout.PREFERRED_SIZE, 281, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCreditName, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCredit, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCreditNo, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCreditTrackNo, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCreditAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        btnDiscountAll.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnDiscountAll.setText("ส่วนลดต่าง ๆ");
        btnDiscountAll.setFocusable(false);
        btnDiscountAll.setRequestFocusEnabled(false);
        btnDiscountAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiscountAllActionPerformed(evt);
            }
        });

        txtDiscountAmount.setEditable(false);
        txtDiscountAmount.setBackground(new java.awt.Color(255, 255, 255));
        txtDiscountAmount.setFont(new java.awt.Font("Tahoma", 1, 28)); // NOI18N
        txtDiscountAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtDiscountAmount.setText("0.00");
        txtDiscountAmount.setFocusable(false);

        jPanelMember.setBackground(new java.awt.Color(255, 255, 153));

        jLabel12.setBackground(new java.awt.Color(255, 255, 153));
        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel12.setText("สมาชิก : ");

        txtMember1.setEditable(false);
        txtMember1.setBackground(new java.awt.Color(0, 102, 204));
        txtMember1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtMember1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMember1.setText(" <ท่านไม่ได้ใช้ระบบสมาชิก> ");
        txtMember1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtMember1.setFocusable(false);
        txtMember1.setRequestFocusEnabled(false);
        txtMember1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtMember1MouseClicked(evt);
            }
        });
        txtMember1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtMember1ActionPerformed(evt);
            }
        });

        txtMember2.setEditable(false);
        txtMember2.setBackground(new java.awt.Color(0, 102, 204));
        txtMember2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtMember2.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtMember2.setText(": แต้มสะสม 0 คะแนน");
        txtMember2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        javax.swing.GroupLayout jPanelMemberLayout = new javax.swing.GroupLayout(jPanelMember);
        jPanelMember.setLayout(jPanelMemberLayout);
        jPanelMemberLayout.setHorizontalGroup(
            jPanelMemberLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelMemberLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtMember1, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(txtMember2, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanelMemberLayout.setVerticalGroup(
            jPanelMemberLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelMemberLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(jLabel12)
                .addComponent(txtMember1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(txtMember2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel6.setText("ใบเสร็จ");

        lbArName.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        panelNumber.setMaximumSize(new java.awt.Dimension(420, 255));
        panelNumber.setRequestFocusEnabled(false);
        panelNumber.setVerifyInputWhenFocusTarget(false);
        panelNumber.setLayout(new java.awt.GridLayout(5, 5));

        btn1000.setBackground(new java.awt.Color(204, 204, 204));
        btn1000.setFont(new java.awt.Font("Tahoma", 1, 28)); // NOI18N
        btn1000.setText("1000");
        btn1000.setAlignmentX(0.5F);
        btn1000.setAutoscrolls(true);
        btn1000.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn1000.setDoubleBuffered(true);
        btn1000.setFocusable(false);
        btn1000.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btn1000.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn1000.setRequestFocusEnabled(false);
        btn1000.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn1000ActionPerformed(evt);
            }
        });
        panelNumber.add(btn1000);

        btn500.setBackground(new java.awt.Color(204, 204, 255));
        btn500.setFont(new java.awt.Font("Tahoma", 1, 28)); // NOI18N
        btn500.setText("500");
        btn500.setAlignmentX(0.5F);
        btn500.setAutoscrolls(true);
        btn500.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn500.setDoubleBuffered(true);
        btn500.setFocusable(false);
        btn500.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btn500.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn500.setRequestFocusEnabled(false);
        btn500.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn500ActionPerformed(evt);
            }
        });
        panelNumber.add(btn500);

        btn100.setBackground(new java.awt.Color(255, 204, 204));
        btn100.setFont(new java.awt.Font("Tahoma", 1, 28)); // NOI18N
        btn100.setText("100");
        btn100.setAlignmentX(0.5F);
        btn100.setAutoscrolls(true);
        btn100.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn100.setDoubleBuffered(true);
        btn100.setFocusable(false);
        btn100.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btn100.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn100.setRequestFocusEnabled(false);
        btn100.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn100ActionPerformed(evt);
            }
        });
        panelNumber.add(btn100);

        btn50.setBackground(new java.awt.Color(153, 204, 255));
        btn50.setFont(new java.awt.Font("Tahoma", 1, 28)); // NOI18N
        btn50.setText("50");
        btn50.setAlignmentX(0.5F);
        btn50.setAutoscrolls(true);
        btn50.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn50.setDoubleBuffered(true);
        btn50.setFocusable(false);
        btn50.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btn50.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn50.setRequestFocusEnabled(false);
        btn50.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn50ActionPerformed(evt);
            }
        });
        panelNumber.add(btn50);

        btn7.setBackground(new java.awt.Color(255, 153, 0));
        btn7.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn7.setText("7");
        btn7.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn7.setFocusable(false);
        btn7.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn7.setRequestFocusEnabled(false);
        btn7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn7ActionPerformed(evt);
            }
        });
        panelNumber.add(btn7);

        btn8.setBackground(new java.awt.Color(255, 153, 0));
        btn8.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn8.setText("8");
        btn8.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn8.setFocusable(false);
        btn8.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn8.setRequestFocusEnabled(false);
        btn8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn8ActionPerformed(evt);
            }
        });
        panelNumber.add(btn8);

        btn9.setBackground(new java.awt.Color(255, 153, 0));
        btn9.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn9.setText("9");
        btn9.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn9.setFocusable(false);
        btn9.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn9.setRequestFocusEnabled(false);
        btn9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn9ActionPerformed(evt);
            }
        });
        panelNumber.add(btn9);

        btn20.setBackground(new java.awt.Color(204, 255, 204));
        btn20.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        btn20.setText("20");
        btn20.setAlignmentX(0.5F);
        btn20.setAutoscrolls(true);
        btn20.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn20.setDoubleBuffered(true);
        btn20.setFocusable(false);
        btn20.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btn20.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn20.setRequestFocusEnabled(false);
        btn20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn20ActionPerformed(evt);
            }
        });
        panelNumber.add(btn20);

        btn4.setBackground(new java.awt.Color(255, 153, 0));
        btn4.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn4.setText("4");
        btn4.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn4.setFocusable(false);
        btn4.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn4.setRequestFocusEnabled(false);
        btn4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn4ActionPerformed(evt);
            }
        });
        panelNumber.add(btn4);

        btn5.setBackground(new java.awt.Color(255, 153, 0));
        btn5.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn5.setText("5");
        btn5.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn5.setFocusable(false);
        btn5.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn5.setRequestFocusEnabled(false);
        btn5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn5ActionPerformed(evt);
            }
        });
        panelNumber.add(btn5);

        btn6.setBackground(new java.awt.Color(255, 153, 0));
        btn6.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn6.setText("6");
        btn6.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn6.setFocusable(false);
        btn6.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn6.setRequestFocusEnabled(false);
        btn6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn6ActionPerformed(evt);
            }
        });
        panelNumber.add(btn6);

        btnCLR.setBackground(new java.awt.Color(0, 102, 204));
        btnCLR.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        btnCLR.setForeground(new java.awt.Color(255, 255, 255));
        btnCLR.setText("CLEAR");
        btnCLR.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnCLR.setFocusable(false);
        btnCLR.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btnCLR.setRequestFocusEnabled(false);
        btnCLR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCLRActionPerformed(evt);
            }
        });
        panelNumber.add(btnCLR);

        btn1.setBackground(new java.awt.Color(255, 153, 0));
        btn1.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn1.setText("1");
        btn1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn1.setFocusable(false);
        btn1.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn1.setRequestFocusEnabled(false);
        btn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn1ActionPerformed(evt);
            }
        });
        panelNumber.add(btn1);

        btn2.setBackground(new java.awt.Color(255, 153, 0));
        btn2.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn2.setText("2");
        btn2.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn2.setFocusable(false);
        btn2.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn2.setRequestFocusEnabled(false);
        btn2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn2ActionPerformed(evt);
            }
        });
        panelNumber.add(btn2);

        btn3.setBackground(new java.awt.Color(255, 153, 0));
        btn3.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn3.setText("3");
        btn3.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn3.setFocusable(false);
        btn3.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn3.setRequestFocusEnabled(false);
        btn3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn3ActionPerformed(evt);
            }
        });
        panelNumber.add(btn3);

        btnExit.setBackground(new java.awt.Color(204, 0, 51));
        btnExit.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnExit.setForeground(new java.awt.Color(255, 255, 255));
        btnExit.setText("(ESC) ออก");
        btnExit.setFocusable(false);
        btnExit.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnExit.setRequestFocusEnabled(false);
        btnExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExitActionPerformed(evt);
            }
        });
        panelNumber.add(btnExit);

        btn0.setBackground(new java.awt.Color(255, 153, 0));
        btn0.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btn0.setText("0");
        btn0.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btn0.setFocusable(false);
        btn0.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btn0.setRequestFocusEnabled(false);
        btn0.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn0ActionPerformed(evt);
            }
        });
        panelNumber.add(btn0);

        btnDot.setBackground(new java.awt.Color(255, 153, 0));
        btnDot.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        btnDot.setText(".");
        btnDot.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnDot.setFocusable(false);
        btnDot.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btnDot.setRequestFocusEnabled(false);
        btnDot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDotActionPerformed(evt);
            }
        });
        panelNumber.add(btnDot);

        btnAR.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        btnAR.setText("00");
        btnAR.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnAR.setFocusable(false);
        btnAR.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btnAR.setRequestFocusEnabled(false);
        btnAR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnARActionPerformed(evt);
            }
        });
        panelNumber.add(btnAR);

        btnAccept.setBackground(new java.awt.Color(0, 153, 0));
        btnAccept.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnAccept.setForeground(new java.awt.Color(51, 51, 0));
        btnAccept.setText("Enter");
        btnAccept.setAlignmentX(0.5F);
        btnAccept.setAutoscrolls(true);
        btnAccept.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btnAccept.setDoubleBuffered(true);
        btnAccept.setFocusable(false);
        btnAccept.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAccept.setMargin(new java.awt.Insets(1, 1, 1, 1));
        btnAccept.setRequestFocusEnabled(false);
        btnAccept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAcceptActionPerformed(evt);
            }
        });
        panelNumber.add(btnAccept);

        jPanel8.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        btnGiftVoucher.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnGiftVoucher.setText("บัตรกำนัล");
        btnGiftVoucher.setFocusable(false);
        btnGiftVoucher.setRequestFocusEnabled(false);
        btnGiftVoucher.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGiftVoucherActionPerformed(evt);
            }
        });

        txtGiftVoucherAmount.setEditable(false);
        txtGiftVoucherAmount.setBackground(new java.awt.Color(255, 255, 255));
        txtGiftVoucherAmount.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtGiftVoucherAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtGiftVoucherAmount.setText("0.00");
        txtGiftVoucherAmount.setFocusable(false);

        txtEntertainAmount.setEditable(false);
        txtEntertainAmount.setBackground(new java.awt.Color(255, 255, 255));
        txtEntertainAmount.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtEntertainAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtEntertainAmount.setText("0.00");
        txtEntertainAmount.setFocusable(false);
        txtEntertainAmount.setMaximumSize(new java.awt.Dimension(6, 300));
        txtEntertainAmount.setMinimumSize(new java.awt.Dimension(6, 300));
        txtEntertainAmount.setPreferredSize(new java.awt.Dimension(6, 300));

        jButton1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jButton1.setText("Entertain");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        btnCredit1.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnCredit1.setText("ลูกหนี้");
        btnCredit1.setFocusable(false);
        btnCredit1.setRequestFocusEnabled(false);
        btnCredit1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCredit1ActionPerformed(evt);
            }
        });

        txtArCode.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtArCode.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtArCode.setFocusable(false);
        txtArCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtArCodeKeyPressed(evt);
            }
        });

        txtArAmount.setEditable(false);
        txtArAmount.setBackground(new java.awt.Color(255, 255, 255));
        txtArAmount.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtArAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtArAmount.setText("0.00");
        txtArAmount.setFocusable(false);
        txtArAmount.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtArAmountKeyPressed(evt);
            }
        });

        bntEarnest.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        bntEarnest.setText("หักคืนเงินมัดจำ");
        bntEarnest.setFocusable(false);
        bntEarnest.setRequestFocusEnabled(false);
        bntEarnest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bntEarnestActionPerformed(evt);
            }
        });

        txtReturnMoneyAmount.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        txtReturnMoneyAmount.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtReturnMoneyAmount.setText("0.00");
        txtReturnMoneyAmount.setFocusable(false);
        txtReturnMoneyAmount.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtReturnMoneyAmountKeyPressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtEntertainAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bntEarnest)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtReturnMoneyAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(btnGiftVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtGiftVoucherAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(btnCredit1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtArCode, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtArAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                            .addComponent(txtReturnMoneyAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bntEarnest, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtEntertainAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnGiftVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtGiftVoucherAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCredit1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtArCode, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtArAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        bntPrintCheckBill1.setBackground(new java.awt.Color(204, 204, 204));
        bntPrintCheckBill1.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        bntPrintCheckBill1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/print.png"))); // NOI18N
        bntPrintCheckBill1.setText("พิมพ์ตรวจสอบ TH");
        bntPrintCheckBill1.setFocusable(false);
        bntPrintCheckBill1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bntPrintCheckBill1.setRequestFocusEnabled(false);
        bntPrintCheckBill1.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bntPrintCheckBill1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bntPrintCheckBill1ActionPerformed(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(51, 51, 51));
        jPanel3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel11.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("ค้างชำระ");

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("เครดิต");

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("วงเงิน");

        lbCredit.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lbCredit.setForeground(new java.awt.Color(255, 255, 255));
        lbCredit.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCredit.setText("0");

        lbCreditMoney.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lbCreditMoney.setForeground(new java.awt.Color(255, 255, 255));
        lbCreditMoney.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCreditMoney.setText("0.00");

        lbCreditAmt.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lbCreditAmt.setForeground(new java.awt.Color(255, 255, 255));
        lbCreditAmt.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbCreditAmt.setText("0.00");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lbCredit, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addGap(18, 18, 18)
                .addComponent(lbCreditMoney, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbCreditAmt, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(146, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11)
                    .addComponent(lbCredit)
                    .addComponent(lbCreditMoney)
                    .addComponent(lbCreditAmt))
                .addContainerGap())
        );

        bntPrintCheckBill2.setBackground(new java.awt.Color(204, 204, 204));
        bntPrintCheckBill2.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        bntPrintCheckBill2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/print.png"))); // NOI18N
        bntPrintCheckBill2.setText("พิมพ์ตรวจสอบ EN");
        bntPrintCheckBill2.setFocusable(false);
        bntPrintCheckBill2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bntPrintCheckBill2.setRequestFocusEnabled(false);
        bntPrintCheckBill2.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bntPrintCheckBill2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bntPrintCheckBill2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(83, 83, 83)
                        .addComponent(lbArName, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(5, 5, 5))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBillNo))
                            .addComponent(jPanel21, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane1)
                            .addComponent(jPanelDiscount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(bntPrintCheckBill1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(bntPrintCheckBill2, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(bntPrintCheckBill, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jPanelMember, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(panelNumber, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel6Layout.createSequentialGroup()
                                        .addComponent(btnDiscountAll, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtDiscountAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(0, 14, Short.MAX_VALUE)))
                        .addContainerGap())))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jPanel21, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtBillNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel6)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanelDiscount, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanelMember, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(bntPrintCheckBill1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(bntPrintCheckBill2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(bntPrintCheckBill, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnDiscountAll, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDiscountAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelNumber, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(193, 193, 193)
                .addComponent(lbArName, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 667, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDiscountAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiscountAllActionPerformed
        backupTempBalance();
        double totalAmount = Double.parseDouble(txtTotalAmount.getText().replace(",", ""));
        DiscountDialog dd = new DiscountDialog(this, true, tableNo, totalAmount, memberBean,
                txtMember1.getText(), txtMember2.getText(), tBean.getServiceAmt());
        dd.setVisible(true);
        if (dd.getDiscountBean() != null) {
            discBean = dd.getDiscountBean();
            txtDiscountAmount.setText("" + discBean.getTotalDiscount());
            loadTableBill();
        } else {
            restoreTempBalance();
        }
        LoadDisc();
    }//GEN-LAST:event_btnDiscountAllActionPerformed

    private void bntPrintCheckBillActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bntPrintCheckBillActionPerformed
        kichenPrint();
//        kichenPrintAfterPrintCheck();
        printBillCheck();
    }//GEN-LAST:event_bntPrintCheckBillActionPerformed

    private void txtCashAmountKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCashAmountKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnAcceptActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_ESCAPE) {
            this.dispose();
        }
    }//GEN-LAST:event_txtCashAmountKeyPressed

    private void txtArCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtArCodeKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtArCode.getText().equals("")) {
                arCodeExits();
            }
        }
    }//GEN-LAST:event_txtArCodeKeyPressed

    private void btnExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExitActionPerformed
        clearTempGift();
        this.dispose();
    }//GEN-LAST:event_btnExitActionPerformed

    private void txtCreditNoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCreditNoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtCreditNo.getText().equals("")) {
                if (txtCreditNo.getText().length() > 16) {
                    MSG.WAR(this, "Over Credit Number:");
                    txtCreditNo.requestFocus();
                    txtCreditNo.selectAll();
                } else {
                    txtCreditNo.setEditable(false);
                    txtCreditTrackNo.requestFocus();
                }
            } else {
//                new Thread(() -> {
                processEDC();
//                }).start();
            }
        }
    }//GEN-LAST:event_txtCreditNoKeyPressed

    private void txtCreditTrackNoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCreditTrackNoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!txtCreditTrackNo.getText().equals("")) {
                if (txtCreditTrackNo.getText().length() > 6) {
                    MSG.WAR(this, "Over Appr Code:");
                    txtCreditTrackNo.selectAll();
                    txtCreditTrackNo.requestFocus();
                } else {
                    trackNoExist();
                }
            }
        }
    }//GEN-LAST:event_txtCreditTrackNoKeyPressed

    private void txtCreditAmountKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCreditAmountKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnAcceptActionPerformed(null);
        }
    }//GEN-LAST:event_txtCreditAmountKeyPressed

    private void txtReturnMoneyAmountKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtReturnMoneyAmountKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            SumReturnMoney(txtReturnMoneyAmount.getText().replace(",", ""), txtTotalAmount.getText().replace(",", ""));
        }
    }//GEN-LAST:event_txtReturnMoneyAmountKeyPressed

    private void txtArAmountKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtArAmountKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnAcceptActionPerformed(null);
        }
    }//GEN-LAST:event_txtArAmountKeyPressed

    private void btn1000ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn1000ActionPerformed
        input("1000");
    }//GEN-LAST:event_btn1000ActionPerformed

    private void btn500ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn500ActionPerformed
        input("500");
    }//GEN-LAST:event_btn500ActionPerformed

    private void btn100ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn100ActionPerformed
        input("100");
    }//GEN-LAST:event_btn100ActionPerformed

    private void btn50ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn50ActionPerformed
        input("50");
    }//GEN-LAST:event_btn50ActionPerformed

    private void btnCLRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCLRActionPerformed
        backspaceText();
    }//GEN-LAST:event_btnCLRActionPerformed

    private void btn7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn7ActionPerformed
        input("7");
    }//GEN-LAST:event_btn7ActionPerformed

    private void btn8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn8ActionPerformed
        input("8");
    }//GEN-LAST:event_btn8ActionPerformed

    private void btn9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn9ActionPerformed
        input("9");
    }//GEN-LAST:event_btn9ActionPerformed

    private void btn4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn4ActionPerformed
        input("4");
    }//GEN-LAST:event_btn4ActionPerformed

    private void btn5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn5ActionPerformed
        input("5");
    }//GEN-LAST:event_btn5ActionPerformed

    private void btn6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn6ActionPerformed
        input("6");
    }//GEN-LAST:event_btn6ActionPerformed

    private void btn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn1ActionPerformed
        input("1");
    }//GEN-LAST:event_btn1ActionPerformed

    private void btn2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn2ActionPerformed
        input("2");
    }//GEN-LAST:event_btn2ActionPerformed

    private void btn3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn3ActionPerformed
        input("3");
    }//GEN-LAST:event_btn3ActionPerformed

    private void btn0ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn0ActionPerformed
        input("0");
    }//GEN-LAST:event_btn0ActionPerformed

    private void btnDotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDotActionPerformed
        input(".");
    }//GEN-LAST:event_btnDotActionPerformed

    private void btnARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnARActionPerformed
        input("00");
    }//GEN-LAST:event_btnARActionPerformed

    private void btnCreditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreditActionPerformed
        txtCreditName.setText("");
        txtCreditNo.setText("");
        txtCreditTrackNo.setText("");
        txtCreditAmount.setText("0.00");

        double cash = 0.00;
        double amount = 0.00;
        try {
            if (txtCashAmount.getText().trim().equals("")) {
                txtCashAmount.setText("0.00");
            }
            cash = Double.parseDouble(txtCashAmount.getText().replace(",", ""));
            amount = Double.parseDouble(txtTotalAmount.getText().replace(",", ""));
        } catch (NumberFormatException e) {
            AppLogUtil.log(PaymentDialog.class, "error", e);
        }

        if (cash == amount || cash > amount) {
            txtCashAmount.requestFocus();
        } else {
            checkBillOK();
            FindCredit findCredit = new FindCredit(this, true);
            findCredit.setVisible(true);
            if (findCredit.getCreditCode() != null) {
                if (!findCredit.getCreditCode().equals("")) {
                    txtCreditName.setText(findCredit.getCreditCode());
                    CreditCharge = findCredit.getCreditCharge();
                    if (CreditCharge != 0.00) {
                        amount = Double.parseDouble(txtTotalAmount.getText().replace(",", ""));
                        amount = amount + (amount * (CreditCharge) / 100);
                        if (!CONFIG.getP_PayBahtRound().equals("O")) {
                            txtTotalAmount.setText(dec.format(NumberUtil.UP_DOWN_NATURAL_BAHT(amount)));
                        } else {
                            txtTotalAmount.setText(dec.format((amount)));
                        }
                    }
                    txtCreditNo.setText("");
                    txtCreditTrackNo.setText("");
                    txtCreditNo.setEditable(true);
                    txtCreditNo.setFocusable(true);
                    txtCreditNo.requestFocus();
                    txtCashAmount.setEditable(false);
                }
            }
        }
    }//GEN-LAST:event_btnCreditActionPerformed

    private void btnCredit1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCredit1ActionPerformed
        txtArCode.setFocusable(true);
        txtArCode.requestFocus();
    }//GEN-LAST:event_btnCredit1ActionPerformed

    private void bntCashActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bntCashActionPerformed
        txtCashAmount.setEditable(true);
        txtCashAmount.setFocusable(true);
        txtCashAmount.selectAll();
        txtCashAmount.requestFocus();
    }//GEN-LAST:event_bntCashActionPerformed

    private void btnGiftVoucherActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGiftVoucherActionPerformed
        GiftVoucherDialog giftDialog = new GiftVoucherDialog(new JFrame(), true, txtGiftVoucherAmount.getText(), txtTotalAmount.getText());
        giftDialog.setVisible(true);
        if (giftDialog.getTotalAmount() > 0) {
            txtGiftVoucherAmount.setText("" + giftDialog.getTotalAmount());
            txtGiftVoucherAmount.selectAll();

            double a = Double.parseDouble(txtTotalAmount.getText().replace(",", ""));
            double b = Double.parseDouble(txtGiftVoucherAmount.getText().replace(",", ""));
            double c = a - b;
            if (c < 0) {
                c = 0;
            }
            txtTotalAmount.setText(NumberUtil.showDouble2(c));
            txtCashAmount.requestFocus();
        } else {
            txtGiftVoucherAmount.setText("0.00");
            txtCashAmount.requestFocus();
        }
    }//GEN-LAST:event_btnGiftVoucherActionPerformed

    private void bntEarnestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bntEarnestActionPerformed
        txtReturnMoneyAmount.setFocusable(true);
        txtReturnMoneyAmount.selectAll();
        txtReturnMoneyAmount.requestFocus();
    }//GEN-LAST:event_bntEarnestActionPerformed

    /**
     * ฝั่งซ้าย (รายการบิล) คงความกว้างเดิม ส่วนฝั่งขวา (ตัวเลข/ส่วนลด/ปุ่มชำระ)
     * ขยายเต็มพื้นที่ที่เหลือของจอ — เขียนทับ horizontal group ของ jPanel6 ตอนรัน
     * เพื่อไม่ต้องแก้โค้ดที่ NetBeans generate
     */
    private void expandRightSide() {
        final javax.swing.GroupLayout l = (javax.swing.GroupLayout) jPanel6.getLayout();
        final javax.swing.GroupLayout.Alignment LD = javax.swing.GroupLayout.Alignment.LEADING;
        final int DS = javax.swing.GroupLayout.DEFAULT_SIZE;
        final int PS = javax.swing.GroupLayout.PREFERRED_SIZE;
        final int MX = Short.MAX_VALUE;
        final javax.swing.LayoutStyle.ComponentPlacement REL = javax.swing.LayoutStyle.ComponentPlacement.RELATED;
        java.awt.Insets in = getInsets();
        int usableW = Toolkit.getDefaultToolkit().getScreenSize().width - in.left - in.right - 2 * 14 - 6;
        final int halfW = Math.max(0, usableW / 2);

        // ฝั่งซ้าย: resizable=false -> กว้างเท่า preferred ของตัวที่กว้างสุด
        javax.swing.GroupLayout.ParallelGroup left = l.createParallelGroup(LD, false)
                .addGroup(l.createSequentialGroup()
                        .addComponent(jPanel22, PS, DS, PS)
                        .addPreferredGap(REL)
                        .addComponent(jLabel6)
                        .addPreferredGap(REL)
                        .addComponent(txtBillNo))
                .addComponent(jPanel21, DS, DS, MX)
                .addComponent(jScrollPane1)
                .addComponent(jPanelDiscount, DS, DS, MX)
                .addGroup(l.createSequentialGroup()
                        .addComponent(bntPrintCheckBill1, PS, 148, PS)
                        .addPreferredGap(REL)
                        .addComponent(bntPrintCheckBill2, PS, 142, PS)
                        .addPreferredGap(REL)
                        .addComponent(bntPrintCheckBill, DS, DS, MX))
                .addComponent(jPanelMember, PS, DS, PS)
                .addComponent(jPanel3, DS, DS, MX)
                // บังคับให้ฝั่งซ้ายกว้างครึ่งหนึ่งของพื้นที่ใช้งาน (หักขอบ/ช่องว่างตรงกลางประมาณ)
                .addGap(halfW, halfW, halfW);

        // ฝั่งขวา: ทุกส่วนยืดเต็มความกว้าง
        javax.swing.GroupLayout.ParallelGroup right = l.createParallelGroup(LD)
                .addComponent(panelNumber, DS, DS, MX)
                .addComponent(jPanel1, DS, DS, MX)
                .addComponent(jPanel2, DS, DS, MX)
                .addComponent(jPanel8, DS, DS, MX)
                .addGroup(l.createSequentialGroup()
                        .addComponent(btnDiscountAll, PS, 160, PS)
                        .addPreferredGap(REL)
                        .addComponent(txtDiscountAmount, DS, DS, MX));

        l.setHorizontalGroup(l.createParallelGroup(LD)
                .addGroup(l.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(l.createParallelGroup(LD)
                                .addGroup(l.createSequentialGroup()
                                        .addGap(83, 83, 83)
                                        .addComponent(lbArName, PS, 375, PS)
                                        .addGap(5, 5, 5))
                                .addGroup(l.createSequentialGroup()
                                        .addGroup(left)
                                        .addPreferredGap(REL)
                                        .addGroup(right)))
                        .addContainerGap()));

        // ===== ภายใน panel ฝั่งขวา: ปุ่มกว้างคงที่ ช่องกรอกยืดตามความกว้าง =====
        final int BTN_W = 160;        // ปุ่มทั่วไป ให้อ่านข้อความได้ครบ
        final int BTN_CREDIT_W = 220; // "บัตรเครดิต (Credit Card)"
        // jPanel1: เงินสด
        txtCashAmount.setMinimumSize(new java.awt.Dimension(100, 35));
        javax.swing.GroupLayout l1 = (javax.swing.GroupLayout) jPanel1.getLayout();
        // ปุ่มชำระด้วย QR Code (PromptPay) อยู่ขวาช่องเงินสด
        btnQrCode.setFont(new java.awt.Font("Tahoma", 1, 14));
        btnQrCode.setText("ชำระด้วย QR Code");
        btnQrCode.setFocusable(false);
        btnQrCode.setRequestFocusEnabled(false);
        for (java.awt.event.ActionListener al : btnQrCode.getActionListeners()) {
            btnQrCode.removeActionListener(al);
        }
        btnQrCode.addActionListener(ev -> payByQrCode());
        l1.setHorizontalGroup(l1.createParallelGroup(LD)
                .addGroup(l1.createSequentialGroup()
                        .addContainerGap()
                        // จอ 1024: ปุ่ม/ช่องหดได้ (min เล็กลง) ไม่ให้ฝั่งขวากว้างเกินที่เหลือ
                        .addComponent(bntCash, 100, BTN_W, BTN_W)
                        .addPreferredGap(REL)
                        .addComponent(txtCashAmount, 100, 383, MX)
                        .addPreferredGap(REL)
                        .addComponent(btnQrCode, 110, BTN_W + 20, BTN_W + 20)
                        .addContainerGap()));
        l1.setVerticalGroup(l1.createParallelGroup(LD)
                .addGroup(l1.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(l1.createParallelGroup(LD)
                                .addComponent(txtCashAmount, PS, 40, PS)
                                .addComponent(bntCash, PS, 40, PS)
                                .addComponent(btnQrCode, PS, 40, PS))
                        .addContainerGap()));

        // jPanel2: บัตรเครดิต
        javax.swing.GroupLayout l2 = (javax.swing.GroupLayout) jPanel2.getLayout();
        l2.setHorizontalGroup(l2.createParallelGroup(LD)
                .addComponent(jPanel5, DS, DS, MX)
                .addGroup(l2.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(l2.createParallelGroup(LD)
                                .addGroup(l2.createSequentialGroup()
                                        .addComponent(txtCreditNo, PS, 122, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtCreditTrackNo, PS, 95, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtCreditAmount, DS, 251, MX))
                                .addGroup(l2.createSequentialGroup()
                                        .addComponent(btnCredit, PS, BTN_CREDIT_W, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtCreditName, DS, 281, MX)))
                        .addContainerGap()));

        // jPanel5: หัวคอลัมน์ (Credit Card NO. / Trace NO / จำนวนเงิน) จัดให้ตรงกับช่องกรอกด้านล่าง + padding
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        javax.swing.GroupLayout l5 = (javax.swing.GroupLayout) jPanel5.getLayout();
        l5.setHorizontalGroup(l5.createParallelGroup(LD)
                .addGroup(l5.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel1, PS, 122, PS)   // ตรงกับ txtCreditNo
                        .addPreferredGap(REL)
                        .addComponent(jLabel2, PS, 95, PS)    // ตรงกับ txtCreditTrackNo
                        .addPreferredGap(REL)
                        .addComponent(jLabel8, DS, 251, MX)   // ตรงกับ txtCreditAmount
                        .addGap(8, 8, 8)                      // ชดเชย inset ข้อความชิดขวาของช่อง
                        .addContainerGap()));
        l5.setVerticalGroup(l5.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(l5.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(jLabel2)
                        .addComponent(jLabel8))
                .addGap(5, 5, 5));

        // jPanel8: Entertain / คืนเงินมัดจำ / Gift Voucher / ลูกหนี้
        javax.swing.GroupLayout l8 = (javax.swing.GroupLayout) jPanel8.getLayout();
        l8.setHorizontalGroup(l8.createParallelGroup(LD)
                .addGroup(l8.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(l8.createParallelGroup(LD)
                                .addGroup(l8.createSequentialGroup()
                                        .addComponent(jButton1, PS, BTN_W, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtEntertainAmount, DS, 115, MX)
                                        .addPreferredGap(REL)
                                        .addComponent(bntEarnest, PS, BTN_W, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtReturnMoneyAmount, DS, 126, MX))
                                .addGroup(l8.createSequentialGroup()
                                        .addComponent(btnGiftVoucher, PS, BTN_W, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtGiftVoucherAmount, DS, 115, MX))
                                .addGroup(l8.createSequentialGroup()
                                        .addComponent(btnCredit1, PS, BTN_W, PS)
                                        .addPreferredGap(REL)
                                        .addComponent(txtArCode, DS, 247, MX)
                                        .addPreferredGap(REL)
                                        .addComponent(txtArAmount, DS, 126, MX)))
                        .addContainerGap()));
    }

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        LoadDisc();
    }//GEN-LAST:event_formWindowOpened

    private void btn20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn20ActionPerformed
        input("20");
    }//GEN-LAST:event_btn20ActionPerformed

    private void txtCreditAmountFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCreditAmountFocusGained
        if (checkStatusCreditData()) {
            trackNoExist();
        }
    }//GEN-LAST:event_txtCreditAmountFocusGained

    private void txtCreditTrackNoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtCreditTrackNoMouseClicked
        if (txtCreditNo.getText().length() > 16) {
            MSG.WAR(this, "Over Credit Number:");
            txtCreditNo.setEnabled(true);
            txtCreditNo.requestFocus();
            txtCreditNo.selectAll();
        } else {
            txtCreditNo.setEditable(false);
        }
        if (txtCreditNo.getText().equals("")) {
            txtCreditNo.setEditable(false);
        }
    }//GEN-LAST:event_txtCreditTrackNoMouseClicked

    private void txtCreditAmountMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtCreditAmountMouseClicked
        if (!txtCreditNo.getText().equals("") || !txtCreditTrackNo.getText().equals("")) {
            if (txtCreditTrackNo.getText().length() > 6) {
                MSG.WAR(this, "Over Appr Code:");
                txtCreditTrackNo.requestFocus();
                txtCreditTrackNo.selectAll();
            }
        }
    }//GEN-LAST:event_txtCreditAmountMouseClicked

    private void btnAcceptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAcceptActionPerformed
        PublicVar.countRound = 0;
        if (!txtCreditName.getText().equals("") && txtCreditNo.getText().equals("") && txtCreditTrackNo.getText().equals("")) {
            MSG.WAR(this, "Credit Cannot Be Blank:");
            return;
        }
        if (!txtCreditName.getText().equals("") && !txtCreditNo.getText().equals("") && txtCreditTrackNo.getText().equals("")) {
            txtCreditTrackNo.requestFocus();
            return;
        }

        BalanceBean balanceBean = checkBillControl.getBalanceByTableNo(tableNo);
        boolean isTakeOrder = isTakeOrder();
        if (balanceBean != null && isTakeOrder == true) {
            MSG.WAR(this, "Food can't pay this Computer:\n เครื่องนี้ไม่สามารถชำระเงินค่าอาหารได้");
        } else {
            checkBillOK();
            markPaymentCompletedIfDone();
        }
    }//GEN-LAST:event_btnAcceptActionPerformed

    /**
     * ชำระด้วย QR Code (PromptPay): แสดง QR พร้อมยอดคงเหลือที่จอลูกค้า (monitor2/3 ที่เป็น sale) ครึ่งขวาของจอ
     * จากนั้นใส่ยอดลงช่องเงินสด แคชเชียร์กด Enter ยืนยันเมื่อลูกค้าโอนแล้ว (บันทึกเป็นเงินสด)
     * ตั้งค่าเลขรับเงินใน connect.ini  เช่น  promptpay,0812345678  (เบอร์โทร 10 หลัก หรือเลขบัตร/ภาษี 13 หลัก)
     */
    private void payByQrCode() {
        if (paymentCompleted || PublicVar.SubTotalOK) {
            return;
        }
        String ppId = com.softpos.connection.database.ConfigFile.getProperties("promptpay");
        double amount = parseAmount(txtTotalAmount.getText());
        if (amount <= 0) {
            MSG.WAR(this, "ไม่มียอดที่ต้องชำระ");
            return;
        }
        String payload = com.softpos.util.PromptPayQr.payload(ppId, amount);
        if (payload == null) {
            MSG.WAR(this, "ยังไม่ได้ตั้งค่า PromptPay ใน connect.ini\nเช่น  promptpay,0812345678  (เบอร์โทร 10 หลัก หรือเลขบัตร/ภาษี 13 หลัก)");
            return;
        }
        com.google.zxing.common.BitMatrix matrix = com.softpos.util.PromptPayQr.matrix(payload);
        if (matrix == null || !AdvertisingScreen.showQr(matrix, amount)) {
            MSG.WAR(this, "ไม่พบจอลูกค้าที่แสดงหน้าขาย (monitor2/monitor3 = sale ใน connect.ini)");
            return;
        }
        txtCashAmount.setEditable(true);
        txtCashAmount.setFocusable(true);
        txtCashAmount.setText(dec.format(amount));
        txtCashAmount.selectAll();
        txtCashAmount.requestFocus();
    }

    /** true เมื่อชำระเงินเสร็จแล้ว (บันทึกบิลแล้ว) — หลังจากนี้ Enter/ESC จะปิดหน้าจอ */
    private boolean paymentCompleted = false;

    /**
     * หลังชำระเสร็จ ช่องเงินสดถูก disable ทำให้ focus หาย ปุ่ม Enter/ESC จึงไม่ทำงาน (ค้าง)
     * จึงย้าย focus มาที่ panel หลัก และเปิดโหมดปิดหน้าจอด้วย Enter/ESC
     * (ใช้ invokeLater เพื่อไม่ให้ Enter ตัวเดียวกันที่เพิ่งกดชำระ ไปปิดหน้าจอทันที)
     */
    private void markPaymentCompletedIfDone() {
        if (!PublicVar.SubTotalOK) {
            return;
        }
        javax.swing.SwingUtilities.invokeLater(() -> {
            if (!isDisplayable()) {
                return;
            }
            paymentCompleted = true;
            jPanel6.setFocusable(true);
            jPanel6.requestFocusInWindow();
        });
    }

    /** ESC = ออกจากหน้าจอได้ทุกเมื่อ, Enter = ออกจากหน้าจอเมื่อชำระเสร็จแล้ว (ไม่ว่า focus อยู่ที่ใด) */
    private void setupExitKeys() {
        javax.swing.JRootPane root = getRootPane();
        javax.swing.InputMap im = root.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        im.put(javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "payExitEsc");
        im.put(javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "payExitEnter");
        root.getActionMap().put("payExitEsc", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (isDisplayable()) {
                    clearTempGift();
                    dispose();
                }
            }
        });
        root.getActionMap().put("payExitEnter", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (paymentCompleted && isDisplayable()) {
                    dispose();
                }
            }
        });
    }

    private void txtCreditTrackNoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCreditTrackNoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCreditTrackNoActionPerformed

    private void txtCreditNoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCreditNoFocusGained
        if (txtCreditName.getText().equals("")) {
            txtCreditAmount.setText("0.00");

            btnCreditActionPerformed(null);
        }
    }//GEN-LAST:event_txtCreditNoFocusGained

    private void txtCreditTrackNoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_txtCreditTrackNoFocusGained
        if (txtCreditNo.getText().equals("")) {
            txtCreditAmount.setText("0.00");
            txtCreditNo.requestFocus();
        }
    }//GEN-LAST:event_txtCreditTrackNoFocusGained

    private void txtCreditAmountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCreditAmountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCreditAmountActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        txtEntertainAmount.setText(txtTotalAmount.getText());
        double b = Double.parseDouble(txtEntertainAmount.getText().replace(",", ""));
        double a = Double.parseDouble(txtTotalAmount.getText().replace(",", ""));
        txtTotalAmount.setText(NumberUtil.showDouble2(a - b));
        txtCashAmount.requestFocus();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void txtMember1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMember1ActionPerformed

    }//GEN-LAST:event_txtMember1ActionPerformed

    private void txtMember1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtMember1MouseClicked
        MemberDialog MBD = new MemberDialog(this, true, tableNo);
        MBD.setVisible(true);
        try {
            this.memberBean = MemmaterController.getMember(MBD.getMemCode());
            BalanceControl.updateProSerTable(tableNo, memberBean);
            if (memberBean != null) {
                txtMember1.setText(memberBean.getMember_NameThai());
                txtMember2.setText("แต้มสะสม : " + memberBean.getMember_TotalScore() + " แต้ม");
            } else {
                txtMember1.setText("เลือกสมาชิก");
                txtMember2.setText("แต้มสะสม : " + "0.00" + " แต้ม");
            }
        } catch (Exception e) {
            MSG.ERR(this, e.getMessage());
        }
        loadTableBill();
        LoadDisc();
    }//GEN-LAST:event_txtMember1MouseClicked

    private void bntPrintCheckBill1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bntPrintCheckBill1ActionPerformed
        PublicVar.languagePrint = "TH";
        kichenPrint();
//        kichenPrintAfterPrintCheck();
        printBillCheck();
    }//GEN-LAST:event_bntPrintCheckBill1ActionPerformed

    private void bntPrintCheckBill2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bntPrintCheckBill2ActionPerformed
        PublicVar.languagePrint = "EN";
        kichenPrint();
//        kichenPrintAfterPrintCheck();
        printBillCheck();
    }//GEN-LAST:event_bntPrintCheckBill2ActionPerformed

    boolean _SubTotalOK = false;

    public void input(String Str) {
        if (txtCashAmount.hasFocus()) {
            String temp = txtCashAmount.getText().replace(",", "");
            String data = Str;
            if (data.equals("1000") || data.equals("500") || data.equals("100") || data.equals("50") || data.equals("20")) {
                if (temp.equals("")) {
                    temp = "0.00";
                } else {
                    temp = temp.replace(",", "");
                }

                double tempD = Double.parseDouble(temp);
                double dataD = Double.parseDouble(data);
                double totalD = tempD + dataD;
                txtCashAmount.setText("" + totalD);
            } else {
                if (temp.equals("0.00")) {
                    temp = "";
                }
                txtCashAmount.setText(temp + Str);
            }
        } else if (txtReturnMoneyAmount.hasFocus()) {
            String temp = txtReturnMoneyAmount.getText().trim();
            if (temp.equals("0.00")) {
                temp = "";
            }
            String data = Str;
            if (data.equals("1000") || data.equals("500") || data.equals("100") || data.equals("50") || data.equals("20")) {
                if (temp.equals("")) {
                    temp = "0.00";
                } else {
                    temp = temp.replace(",", "");
                }
                double tempD = Double.parseDouble(temp);
                double dataD = Double.parseDouble(data);
                double totalD = tempD + dataD;
                txtReturnMoneyAmount.setText("" + totalD);
            } else {
                txtReturnMoneyAmount.setText(temp + Str);
            }
        } else if (txtGiftVoucherAmount.hasFocus()) {
            String temp = txtGiftVoucherAmount.getText().trim();
            String data = Str;
            if (data.equals("1000") || data.equals("500") || data.equals("100") || data.equals("50") || data.equals("20")) {
                if (temp.equals("")) {
                    temp = "0.00";
                } else {
                    temp = temp.replace(",", "");
                }
                double tempD = Double.parseDouble(temp);
                double dataD = Double.parseDouble(data);
                double totalD = tempD + dataD;
                txtGiftVoucherAmount.setText("" + totalD);
            } else {
                txtGiftVoucherAmount.setText(temp + Str);
            }
        } else if (txtCreditAmount.hasFocus()) {
            String temp = txtCreditAmount.getText().trim();
            String data = Str;
            if (data.equals("1000") || data.equals("500") || data.equals("100") || data.equals("50") || data.equals("20")) {
                if (temp.equals("")) {
                    temp = "0.00";
                } else {
                    temp = temp.replace(",", "");
                }
                double tempD = Double.parseDouble(temp);
                double dataD = Double.parseDouble(data);
                double totalD = tempD + dataD;
                txtCreditAmount.setText("" + totalD);
            } else {
                txtCreditAmount.setText(temp + Str);
            }
        } else if (txtCreditNo.hasFocus()) {
            String temp = txtCreditNo.getText().trim();
            txtCreditNo.setText(temp + Str);
        } else if (txtCreditTrackNo.hasFocus()) {
            String temp = txtCreditTrackNo.getText().trim();
            txtCreditTrackNo.setText(temp + Str);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Digital_Msg;
    private javax.swing.JButton bntCash;
    private javax.swing.JButton bntEarnest;
    private javax.swing.JButton bntPrintCheckBill;
    private javax.swing.JButton bntPrintCheckBill1;
    private javax.swing.JButton bntPrintCheckBill2;
    private javax.swing.JButton btn0;
    private javax.swing.JButton btn1;
    private javax.swing.JButton btn100;
    private javax.swing.JButton btn1000;
    private javax.swing.JButton btn2;
    private javax.swing.JButton btn20;
    private javax.swing.JButton btn3;
    private javax.swing.JButton btn4;
    private javax.swing.JButton btn5;
    private javax.swing.JButton btn50;
    private javax.swing.JButton btn500;
    private javax.swing.JButton btn6;
    private javax.swing.JButton btn7;
    private javax.swing.JButton btn8;
    private javax.swing.JButton btn9;
    private javax.swing.JButton btnAR;
    private javax.swing.JButton btnAccept;
    private javax.swing.JButton btnCLR;
    private javax.swing.JButton btnCredit;
    private javax.swing.JButton btnCredit1;
    private javax.swing.JButton btnDiscountAll;
    private javax.swing.JButton btnDot;
    private javax.swing.JButton btnExit;
    private final javax.swing.JButton btnQrCode = new javax.swing.JButton();
    private javax.swing.JButton btnGiftVoucher;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanelDiscount;
    private javax.swing.JPanel jPanelMember;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbAddMoney;
    private javax.swing.JLabel lbArName;
    private javax.swing.JLabel lbCredit;
    private javax.swing.JLabel lbCreditAmt;
    private javax.swing.JLabel lbCreditMoney;
    private javax.swing.JLabel lblTableNo;
    private javax.swing.JPanel panelNumber;
    private javax.swing.JTable tblShowBalance;
    private javax.swing.JTextField txtArAmount;
    private javax.swing.JTextField txtArCode;
    private javax.swing.JTextField txtBillNo;
    private javax.swing.JTextField txtCashAmount;
    private javax.swing.JTextField txtCreditAmount;
    private javax.swing.JTextField txtCreditName;
    private javax.swing.JTextField txtCreditNo;
    private javax.swing.JTextField txtCreditTrackNo;
    private javax.swing.JTextField txtDiscountAmount;
    private javax.swing.JTextField txtEntertainAmount;
    private javax.swing.JTextField txtGiftVoucherAmount;
    private javax.swing.JTextField txtItemDisc;
    private javax.swing.JTextField txtMember1;
    private javax.swing.JTextField txtMember2;
    private javax.swing.JTextField txtPromotion;
    private javax.swing.JTextField txtReturnMoneyAmount;
    private javax.swing.JTextField txtSubTotal;
    private javax.swing.JLabel txtTotalAmount;
    private javax.swing.JLabel txtTotalCash;
    private javax.swing.JTextField txtTotalService;
    // End of variables declaration//GEN-END:variables

    private void initTable() {
        tblShowBalance.setShowGrid(true);
        tblShowBalance.setGridColor(Color.gray);
        tblShowBalance.setRowHeight(35);

        JTableUtility.alignColumn(tblShowBalance, 2, "right");
        JTableUtility.alignColumn(tblShowBalance, 3, "right");
        JTableUtility.alignColumn(tblShowBalance, 4, "right");

        JTableHeader header = tblShowBalance.getTableHeader();
        header.setFont(new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 14));

        model = (DefaultTableModel) tblShowBalance.getModel();
        lbArName.setText("");
        lbCredit.setText("");
        lbCreditMoney.setText("");
        lbCreditAmt.setText("");
        CONFIG = POSConfigSetup.Bean();
        loadTableBill();
    }

    private void loadTableBill() {
        TableFileControl tfCon = AppContext.getTableFileControl();
        tBean = tfCon.getDataByTCode(tableNo);
        double totalDiscount;
        totalDiscount = tBean.getProDiscAmt() + tBean.getSpaDiscAmt() + tBean.getCuponDiscAmt()
                + tBean.getFastDiscAmt() + tBean.getEmpDiscAmt() + tBean.getTrainDiscAmt()
                + tBean.getSubDiscAmt() + tBean.getDiscBath() + tBean.getItemDiscAmt();
        txtTotalCash.setText(dec.format(tBean.getTAmount() - totalDiscount));
        txtBillNo.setText("WAIT");

        POSConfigSetup config = PosControl.getData();
        BalanceControl bc = AppContext.getBalanceControl();
        double NetTotalUpDown = 0;
        if (!config.getP_PayBahtRound().equals("O")) {
            NetTotalUpDown = NumberUtil.UP_DOWN_NATURAL_BAHT(tBean.getNetTotal() - totalDiscount);
        } else {
            NetTotalUpDown = tBean.getNetTotal() - totalDiscount;
        }
        if (config.getP_VatType().equals("I")) {
            if (!CONFIG.getP_PayBahtRound().equals("O")) {
                txtTotalAmount.setText(dec.format(NumberUtil.UP_DOWN_NATURAL_BAHT(tBean.getNetTotal())));
            } else {
                txtTotalAmount.setText(dec.format((tBean.getNetTotal())));
            }
        }
        if (config.getP_VatType().equals("E")) {
            NetTotalUpDown = tBean.getTAmount() - totalDiscount + tBean.getServiceAmt();
            double vat = 0;
            vat = (NetTotalUpDown * 7 / 100);
            NetTotalUpDown = NetTotalUpDown + vat;
            txtTotalAmount.setText((dec.format(NumberUtil.UP_DOWN_NATURAL_BAHT(NetTotalUpDown))));
        }

        int size = model.getRowCount();
        for (int i = 0; i < size; i++) {
            model.removeRow(0);
        }

        //ถ้า posconfig PrintSum=Y พิมพืใบเสร็จเป็นยอดรวม
        if (config.getP_PrintSum().equals("Y")) {
            // แสดงรายการเหมือนหน้า MainSale (แยกบรรทัดตามที่สั่ง เรียงตาม r_index)
            for (BalanceBean bean : bc.loadTableBalance(tableNo)) {
                if ("V".equals(bean.getR_Void())) {
                    continue;
                }
                String etd = bean.getR_ETD() == null ? "" : bean.getR_ETD();
                String pName = (etd + " " + bean.getR_PName()).trim();
                if (bean.getR_Index() != null && bean.getR_Index().equals(bean.getR_LinkIndex())) {
                    pName = "<html><b><font color=blue>" + pName + "</font></b></html>";
                }
                model.addRow(new Object[]{
                    bean.getR_PluCode(), pName,
                    dec.format(bean.getR_Quan()), dec.format(bean.getR_Price()), dec.format(bean.getR_Total())
                });
                String[] opts = {bean.getR_Opt1(), bean.getR_Opt2(), bean.getR_Opt3(), bean.getR_Opt4(),
                    bean.getR_Opt5(), bean.getR_Opt6(), bean.getR_Opt7(), bean.getR_Opt8(), bean.getR_Opt9()};
                StringBuilder sb = new StringBuilder();
                for (String o : opts) {
                    if (o != null && !o.isEmpty()) {
                        sb.append(sb.length() == 0 ? "  + " : "").append(o).append(",");
                    }
                }
                if (sb.length() > 0) {
                    model.addRow(new Object[]{"", sb.toString()});
                }
            }
            if (!tBean.getMemCode().equals("")) {
                txtMember1.setText(memberBean.getMember_NameThai());
                txtMember2.setText(intFM.format(memberBean.getMember_TotalScore()));
            } else {
                txtMember1.setText("เลือกสมาชิก");
                txtMember2.setText("0.00");
            }
            txtItemDisc.setText("" + dec.format(tBean.getItemDiscAmt()));
            txtPromotion.setText("" + dec.format(tBean.getProDiscAmt()));
            txtSubTotal.setText("" + dec.format(tBean.getSubDiscAmt()));
            txtTotalService.setText("" + dec.format(tBean.getServiceAmt()));
            txtSubTotal.setText(dec.format(totalDiscount));
            bntCashActionPerformed(null);
        }
        originalGrandTotal = parseAmount(txtTotalAmount.getText());
        loadOrderItems(bc);
        pushPaymentInfo();
    }

    /** โหลดรายการอาหารสำหรับแสดงบนจอที่ 2 (ไม่ขึ้นกับ config PrintSum) */
    private void loadOrderItems(BalanceControl bc) {
        orderItems = new java.util.ArrayList<>();
        DecimalFormat qtyFmt = new DecimalFormat("#,##0.##");
        // ใช้ข้อมูลชุดเดียวกับ MainSale (รายการแยกบรรทัด ไม่รวมยอด)
        for (BalanceBean b : bc.loadTableBalance(tableNo)) {
            if ("V".equals(b.getR_Void())) {
                continue;
            }
            String pluCode = b.getR_PluCode();
            if (pluCode == null || pluCode.trim().isEmpty()) {
                continue;
            }
            String etd = b.getR_ETD() == null ? "" : b.getR_ETD();
            String name = (etd + " " + b.getR_PName()).trim();
            double quan = b.getR_Quan();
            String qty = (quan == Math.floor(quan)) ? String.valueOf((int) quan) : qtyFmt.format(quan);
            orderItems.add(new SaleInfoPanel.Item(name, qty, dec.format(b.getR_Total())));
        }
    }

    private double parseAmount(String text) {
        try {
            return Double.parseDouble(text.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void pushPaymentInfo() {
        java.util.List<SaleInfoPanel.Item> payLines = new java.util.ArrayList<>();

        double cashAmt = parseAmount(txtCashAmount.getText());
        if (cashAmt > 0) {
            payLines.add(new SaleInfoPanel.Item("เงินสด", "", dec.format(cashAmt)));
        }

        double creditAmt = parseAmount(txtCreditAmount.getText());
        if (creditAmt > 0) {
            String cName = txtCreditName.getText().trim().isEmpty() ? "บัตรเครดิต" : "บัตร " + txtCreditName.getText().trim();
            payLines.add(new SaleInfoPanel.Item(cName, "", dec.format(creditAmt)));
        }

        double giftAmt = parseAmount(txtGiftVoucherAmount.getText());
        if (giftAmt > 0) {
            payLines.add(new SaleInfoPanel.Item("Gift Voucher", "", dec.format(giftAmt)));
        }

        double arAmt = parseAmount(txtArAmount.getText());
        if (arAmt > 0) {
            payLines.add(new SaleInfoPanel.Item("ลูกหนี้ AR", "", dec.format(arAmt)));
        }

        double entertainAmt = parseAmount(txtEntertainAmount.getText());
        if (entertainAmt > 0) {
            payLines.add(new SaleInfoPanel.Item("Entertainment", "", dec.format(entertainAmt)));
        }

        double returnAmt = parseAmount(txtReturnMoneyAmount.getText());
        if (returnAmt > 0) {
            payLines.add(new SaleInfoPanel.Item("หักมัดจำ", "", dec.format(returnAmt)));
        }

        boolean isPaid = "เงินทอน".equals(Digital_Msg.getText());
        double change = isPaid ? parseAmount(txtTotalAmount.getText()) : 0;

        AdvertisingScreen.showPaymentInfo(tableNo, orderItems, payLines, originalGrandTotal, change);
    }

    @Override
    public void setVisible(boolean visible) {
        if (!visible) {
            AdvertisingScreen.showAds();
        }
        super.setVisible(visible);
    }

    @Override
    public void dispose() {
        AdvertisingScreen.showAds();
        super.dispose();
    }

    private void backspaceText() {
        if (txtReturnMoneyAmount.hasFocus()) {
            txtReturnMoneyAmount.setText("0.00");
            txtReturnMoneyAmount.selectAll();
        } else if (txtCashAmount.hasFocus()) {
            txtCashAmount.setText("0.00");
            txtCashAmount.selectAll();
        } else if (txtCreditNo.hasFocus()) {
            txtCreditNo.setText("");
        } else if (txtCreditTrackNo.hasFocus()) {
            txtCreditTrackNo.setText("");
        } else if (txtCreditAmount.hasFocus()) {
            txtCreditAmount.setText("0.00");
        } else if (txtGiftVoucherAmount.hasFocus()) {
            txtGiftVoucherAmount.setText("0.00");
        }
    }

    private void checkBillPayment() {
        DecimalFormat DecFmt = new DecimalFormat("##0.00");
        double tmpNetTotal;
        double totalDiscount = Double.parseDouble(txtDiscountAmount.getText().replace(",", ""));
        double totalItemDisc = Double.parseDouble(txtItemDisc.getText().replace(",", ""));
        POSConfigSetup config = PosControl.getData();
        double netTotal = Double.parseDouble(DecFmt.format(tBean.getNetTotal()));
        if (config.getP_VatType().equals("I")) {
            netTotal = Double.parseDouble(DecFmt.format(tBean.getNetTotal()));
        }
        if (config.getP_VatType().equals("E")) {
            netTotal = ((tBean.getTAmount() - totalDiscount + tBean.getServiceAmt()));
            netTotal = netTotal + (netTotal * 7 / 100);
        }
        tmpNetTotal = Double.parseDouble(DecFmt.format(tBean.getNetTotal()));
        if (!config.getP_PayBahtRound().equals("O")) {
            netTotal = NumberUtil.UP_DOWN_NATURAL_BAHT(netTotal);
        } else {
            netTotal = (netTotal);
        }

        double returnMoney = Double.parseDouble(txtReturnMoneyAmount.getText().replace(",", ""));
        if (returnMoney > netTotal) {
            MSG.WAR(this, "**** ยอดการหักคืนเงินมัดจำ (Earnest-Return) มากกว่ายอดที่ต้องจ่ายจริง ****");
            txtReturnMoneyAmount.selectAll();
            return;
        }
        double returnGift = Double.parseDouble(txtGiftVoucherAmount.getText().replace(",", ""));
        double returnCash = Double.parseDouble(txtCashAmount.getText().replace(",", ""));
        double saveAR = Double.parseDouble(txtArAmount.getText().replace(",", ""));
        double saveCredit = Double.parseDouble(txtCreditAmount.getText().replace(",", ""));
        double saveEntertain = Double.parseDouble(txtEntertainAmount.getText().replace(",", ""));
        PublicVar.b_entertain = saveEntertain;
        double Entertain = PublicVar.b_entertain;
        if (saveAR > 0 && saveCredit > 0) {
            PublicVar.SubTotalOK = true;
            return;
        }
        double totalPayment = returnMoney + returnGift + returnCash;
        if (totalPayment >= (netTotal)) {
            Digital_Msg.setText("เงินทอน");
            double ton;

            if (!CONFIG.getP_PayBahtRound().equals("O")) {
                ton = NumberUtil.UP_DOWN_NATURAL_BAHT(netTotal) - totalPayment;
            } else {
                ton = netTotal - totalPayment;
            }
            if (ton < 0) {
                ton *= -1;
            }
            txtTotalAmount.setForeground(Color.RED);
            txtTotalAmount.setText(dec.format(ton));

            BillNoBean billBean = new BillNoBean();
            billBean.setB_PayAmt(totalPayment);
            billBean.setB_Ton(ton);
            // for AR
            billBean.setB_AccrCode(txtArCode.getText());
            billBean.setB_AccrAmt(saveAR);
            int creditDay = 0;
            if (!lbCredit.getText().trim().equals("")) {
                try {
                    creditDay = Integer.parseInt(lbCredit.getText());
                } catch (NumberFormatException e) {
                    AppLogUtil.log(PaymentDialog.class, "error", e);
                    creditDay = 0;
                }
            }

            billBean.setB_SubDiscBath(tBean.getDiscBath());
            billBean.setB_AccrCr(creditDay);

            // for giftvoucher
            billBean.setB_GiftVoucher(returnGift);

            // for EntertainPayment
            billBean.setB_Entertain1(Entertain);

            // for cash
            if (!CONFIG.getP_PayBahtRound().equals("O")) {
                billBean.setB_NetDiff(tmpNetTotal - netTotal);
            } else {
                billBean.setB_NetDiff(tmpNetTotal - netTotal);
            }
//            billBean.setB_Total(netTotal);
            billBean.setB_Total(billBean.getB_Food() + billBean.getB_Drink() + billBean.getB_Product());
            billBean.setB_Cash(returnCash - ton);

            billBean.setB_ItemDiscAmt(totalItemDisc);
            billBean.setB_NetTotal(netTotal);

            // for credit
            billBean.setB_CrCode1(txtCreditName.getText());
            billBean.setB_CardNo1(txtCreditNo.getText());
            billBean.setB_AppCode1(txtCreditTrackNo.getText());
            billBean.setB_CrAmt1(saveCredit);

            // for earnest
            billBean.setB_Earnest(returnMoney);

            TableFileControl tfCon = AppContext.getTableFileControl();
            TableFileBean tableFileBean = tfCon.getDataByTCode(tableNo);

            //get from bean
            if (tableFileBean.getServiceAmt() < 0) {
                tableFileBean.setServiceAmt(0);
            }
            billBean.setB_ServiceAmt(tableFileBean.getServiceAmt());
            billBean.setB_CuponDiscAmt(tableFileBean.getCuponDiscAmt());
            billBean.setB_FastDiscAmt(tableFileBean.getFastDiscAmt());
            billBean.setB_FastDisc(tableFileBean.getFastDisc());
            billBean.setB_EmpDiscAmt(tableFileBean.getEmpDiscAmt());
            billBean.setB_EmpDisc(tableFileBean.getEmpDisc());
            billBean.setB_TrainDiscAmt(tableFileBean.getTrainDiscAmt());
            billBean.setB_TrainDisc(tableFileBean.getTrainDisc());
            billBean.setB_MemDiscAmt(tableFileBean.getMemDiscAmt());
            billBean.setB_MemDisc(tableFileBean.getMemDisc());
            billBean.setB_SubDisc(tableFileBean.getSubDisc());
            billBean.setB_SubDiscAmt(tableFileBean.getSubDiscAmt());

            //set for MemberScore
            if (memberBean != null) {
                if (!memberBean.getMember_Code().equals("")) {
                    billBean.setB_SumScore(memberBean.getMember_TotalScore());
                }
            }
            BillControl billControl = AppContext.getBillControl();
            PublicVar.SubTotalOK = true;
            foodCenterPrintKitchen();
            String billNoRef;
            try {
                billNoRef = billControl.saveBillNo(tableNo, billBean);
            } catch (RuntimeException e) {
                foodCenterQueueFailed();
                throw e;
            }
            txtBillNo.setText(billNoRef);
            foodCenterQueueDone(billNoRef);

            //clear tempset
            clearTempSet(tableNo);
            lockScreen1(false);
            UpdateMember("Del");
            txtCashAmount.setEnabled(false);
            return;
        }
        if (saveCredit == netTotal || saveAR == netTotal || (saveCredit + returnCash) == netTotal
                || saveEntertain == netTotal || returnGift + returnCash + saveCredit == netTotal) {
            Digital_Msg.setText("เงินทอน");
            double ton = 0;
            txtTotalAmount.setForeground(Color.RED);
            txtTotalAmount.setText(dec.format(ton));
            BillNoBean billBean = new BillNoBean();

            billBean.setB_PayAmt(totalPayment);
            // set ton
            billBean.setB_Ton(ton);

            // for AR
            billBean.setB_AccrCode(txtArCode.getText());
            billBean.setB_AccrAmt(saveAR);
            int creditDay;
            try {
                creditDay = Integer.parseInt(lbCredit.getText());
            } catch (NumberFormatException e) {
                AppLogUtil.log(PaymentDialog.class, "error", e);
                creditDay = 0;
            }
            billBean.setB_AccrCr(creditDay);

            // for giftvoucher
            billBean.setB_GiftVoucher(returnGift);

            // for cash                
            billBean.setB_SubDiscBath(tBean.getDiscBath());
            billBean.setB_Total(netTotal);
            billBean.setB_Cash(returnCash);

            if (tBean.getServiceAmt() < 0) {
                tBean.setServiceAmt(0);
            }
            billBean.setB_ServiceAmt(tBean.getServiceAmt());
            billBean.setB_ItemDiscAmt(totalItemDisc);
            billBean.setB_NetTotal(tmpNetTotal);

            // for earnest
            billBean.setB_Earnest(returnMoney);

            // for EntertainPay
            billBean.setB_Entertain1(saveEntertain);

            // for credit
            billBean.setB_CrCode1(txtCreditName.getText());
            billBean.setB_CardNo1(txtCreditNo.getText());
            billBean.setB_AppCode1(txtCreditTrackNo.getText());
            billBean.setB_CrAmt1(saveCredit);

            billBean.setB_CuponDiscAmt(tBean.getCuponDiscAmt());
            billBean.setB_FastDiscAmt(discBean.getFestDiscount());
            billBean.setB_FastDisc(discBean.getStrFestDiscount());
            billBean.setB_EmpDiscAmt(discBean.getEmpDiscount());
            billBean.setB_EmpDisc(discBean.getStrEmpDiscount());
            billBean.setB_TrainDiscAmt(discBean.getTrainDiscount());
            billBean.setB_TrainDisc(discBean.getStrTrainDiscount());
            billBean.setB_MemDiscAmt(discBean.getMemDiscount());
            billBean.setB_MemDisc(discBean.getStrMemDiscount());
            billBean.setB_SubDisc(discBean.getStrCuponDiscount());
            billBean.setB_SubDiscAmt(discBean.getCuponDiscount());

            BillControl billControl = AppContext.getBillControl();
            PublicVar.SubTotalOK = true;
            if (!CONFIG.getP_PayBahtRound().equals("O")) {
                double cashPay = Double.parseDouble(txtCashAmount.getText().trim().replace(",", ""));
                billBean.setB_NetDiff(tmpNetTotal - (cashPay + saveCredit + saveEntertain + saveAR + returnGift));
            } else {
                billBean.setB_NetDiff(tmpNetTotal - netTotal);
            }
            if (memberBean != null) {
                if (!memberBean.getMember_Code().equals("")) {
                    billBean.setB_SumScore(memberBean.getMember_TotalScore());
                }
            }
            foodCenterPrintKitchen();
            String billNoRef2;
            try {
                billNoRef2 = billControl.saveBillNo(tableNo, billBean);
            } catch (RuntimeException e) {
                foodCenterQueueFailed();
                throw e;
            }
            foodCenterQueueDone(billNoRef2);

            PublicVar.MemberAlready = false;
            lockScreen1(false);
            UpdateMember("Del");

            return;
        }

        // กรณีใส่จำนวนเงินไม่ครบ
        double total = netTotal - returnCash - returnGift - saveEntertain;
        txtTotalAmount.setText(dec.format((total)));
    }

    private void printBillCheck() {
        TestEventBus.fire(TestEventBus.Event.BILL_PRINTED, "table=" + tableNo);
        new Thread(() -> {
            PPrint print = new PPrint();
            if (PublicVar.useprint && PublicVar.printdriver == false) {
                print.printCheckBill(tableNo);
            } else {
                print.printCheckBillDriver(tableNo);
            }
        }).start();
    }

    private void lockScreen1(boolean b) {
        jButton1.setEnabled(b);
        btnGiftVoucher.setEnabled(b);
        bntCash.setEnabled(b);
        btnCredit.setEnabled(b);
        btnDiscountAll.setEnabled(b);
        txtCreditNo.setEnabled(b);
        txtCreditTrackNo.setEnabled(b);
        txtCreditAmount.setEnabled(b);
        txtCashAmount.setEditable(b);
        panelNumber.setEnabled(b);
        btnExit.setEnabled(true);
        btnAccept.setEnabled(true);
        btnAccept.setFocusable(true);
    }

    private void trackNoExist() {
        try {
            String strTotalAmount = txtTotalAmount.getText().replace(",", "");
            double TotalAmount = Double.parseDouble(strTotalAmount);
            txtCreditAmount.setFocusable(true);
            txtCreditAmount.setText("" + TotalAmount);
            txtCreditAmount.requestFocus();
        } catch (NumberFormatException e) {
            AppLogUtil.log(PaymentDialog.class, "error", e);
        }
    }

    private void arCodeExits() {
        CustFileBean custFileBean = checkBillControl.getCustFileBySpCode(txtArCode.getText());
        if (custFileBean != null) {
            lbArName.setText(custFileBean.getSp_desc());
            lbCredit.setText("" + custFileBean.getSp_cr());
            lbCreditMoney.setText("" + custFileBean.getSp_cramt());

            AccrBean accrBean = checkBillControl.getTotalAccrByArCode(txtArCode.getText());
            if (accrBean != null) {
                lbCreditAmt.setText("" + accrBean.getTotal());
            } else {
                lbCreditAmt.setText("0.00");
            }
            txtArAmount.setFocusable(true);
            txtArAmount.setText(txtTotalAmount.getText());
            txtArAmount.requestFocus();
            txtArAmount.selectAll();
        } else {
            //แจ้งเตือนให้เพิ่มลูกค้าเพื่อเป็นหนี้ใหม่
            boolean confirm = MSG.CONF(this, "ไม่พบรหัสลูกหนี้ " + txtArCode.getText() + " ในแฟ้มข้อมูลลูกหนี้ .. ต้องการเพิ่มใหม่หรือไม่ ?");
            if (confirm) {
                AddNewArCustomer addNew = new AddNewArCustomer(new JFrame(), true);
                addNew.setVisible(true);
            }
        }
    }

    private void SumReturnMoney(String Ret, String Amt) {
        if (Ret.equals("") || Ret.equals("0") || Ret.equals("0.00")) {
            txtReturnMoneyAmount.setText("0.00");
            ReturnSum(txtTotalCash.getText().replace(",", ""), txtTotalService.getText().replace(",", ""));
        } else {
            double R = Double.parseDouble(Ret);
            double A = Double.parseDouble(Amt);

            txtTotalAmount.setText(dec.format(A - R));
            txtCashAmount.requestFocus();
        }
    }

    private void ReturnSum(String TCash, String TService) {
        double TC = Double.parseDouble(TCash);
        double TS = Double.parseDouble(TService);

        double SumCS = TC + TS;
        txtTotalAmount.setText(dec.format(SumCS));
        txtCashAmount.requestFocus();
    }

    private void LoadDisc() {
        TableFileBean tableFileBean = checkBillControl.loadDiscByTableNo(tableNo);
        if (tableFileBean != null) {
            txtDiscountAmount.setText("" + tableFileBean.getTAmount());
        }
    }

    private void clearTempSet(String tableNo) {
        mysqlConnect.open(this.getClass());
        String sql = "delete from tempset "
                + "where PTableNo='" + tableNo + "'";
        mysqlConnect.executeUpdate(sql);
        mysqlConnect.close();
    }

    private void checkBillOK() {
        if (txtCreditNo.getText().length() > 16 || txtCreditTrackNo.getText().length() > 6) {
            MSG.WAR(this, "Over Credit Number Or Over Appr Code : Please Check!");
            txtCreditNo.setEditable(true);
            txtCreditTrackNo.setEditable(true);
            return;
        }
        if (txtCreditNo.hasFocus()) {
            txtCreditTrackNo.setFocusable(true);
            txtCreditTrackNo.requestFocus();
            return;
        }
        if (txtCreditTrackNo.hasFocus()) {
            trackNoExist();
            return;
        }
        if (txtArCode.hasFocus()) {
            arCodeExits();
            return;
        }
        if (PublicVar.SubTotalOK) {
            this.dispose();
            jPanel6.setVisible(false);
            return;
        }

        TestEventBus.fire(TestEventBus.Event.PAYMENT_CONFIRMED, "table=" + tableNo);
        checkBillPayment();
        pushPaymentInfo();
    }

    private void backupTempBalance() {
        mysqlConnect.open(this.getClass());
        String sql1 = "delete from temp_balance where r_table='" + tableNo + "'";
        String sql2 = "insert ignore into temp_balance select * from balance "
                + "where r_table='" + tableNo + "' order by r_index";
        mysqlConnect.executeUpdate(sql1);
        mysqlConnect.executeUpdate(sql2);
        mysqlConnect.close();
    }

    private void restoreTempBalance() {
        mysqlConnect.open(this.getClass());
        if (checkBillControl.restoreTempBalance(tableNo)) {
            String sql1 = "delete from balance where r_table='" + tableNo + "'";
            String sql2 = "insert into balance select * from temp_balance where r_table='" + tableNo + "' order by r_index";
            mysqlConnect.executeUpdate(sql1);
            mysqlConnect.executeUpdate(sql2);
        }
        mysqlConnect.close();
    }

    private void clearTempGift() {
        mysqlConnect.open(this.getClass());
        mysqlConnect.executeUpdate("delete from tempgift");
        mysqlConnect.close();
    }

    private boolean checkStatusCreditData() {
        if (txtCreditName.getText().equals("")) {
            btnCreditActionPerformed(null);
            return false;
        }
        if (txtCreditNo.getText().equals("")) {
            txtCreditNo.requestFocus();
            return false;
        }
        if (txtCreditTrackNo.getText().equals("")) {
            txtCreditTrackNo.requestFocus();
            return false;
        } else {
            return true;
        }
    }

    private boolean isTakeOrder() {
        POSHWSetup posHwSetup = PosControl.getData(PublicVar.MACNO);
        return "Y".equals(posHwSetup.getTakeOrderChk());
    }

    public void UpdateMember(String choice) {
        String sql = "";
        mysqlConnect.open(this.getClass());
        if (choice.equals("Ins")) {
        } else {
            sql = "Update tablefile "
                    + "set memcode='',memname='',memdisc='',memdiscamt='0',nettotal=tamount "
                    + "where tcode='" + tableNo + "'";
        }
        switch (choice) {
            case "Ins":
                mysqlConnect.executeUpdate(sql);
                break;
            case "Del":
                mysqlConnect.executeUpdate(sql);
                break;
        }
        
        mysqlConnect.close();
    }

    private int foodCenterQueueId = -1;

    /**
     * FoodCenter: payment is complete, so allocate the queue number and print to the kitchen
     * (MainSale.kichenPrint) with that number. Must run before saveBillNo, which clears the balance.
     */
    private void foodCenterPrintKitchen() {
        if (!QueueService.isFoodCenter() || foodCenterQueueId > 0) {
            return;
        }
        String customer = "";
        if (memberBean != null && memberBean.getMember_Code() != null && !memberBean.getMember_Code().isEmpty()) {
            customer = memberBean.getMember_NameThai();
        }
        foodCenterQueueId = QueueService.createQueue(tableNo, customer);
        int queueNo = foodCenterQueueId > 0 ? QueueService.getQueueNo(foodCenterQueueId) : 0;
        if (queueNo <= 0) {
            MSG.WAR(this, "สร้างเลขคิวไม่สำเร็จ ระบบจะพิมพ์ออกครัวโดยไม่มีเลขคิว");
        }
        QueueService.setKitchenQueueNo(queueNo);
        QueueService.setReceiptQueueNo(queueNo); // read while saveBillNo prints the receipt
        // same table state as the sale screen: form 3/8 only print a table with TOnAct='N'
        TableFileControl tableFileControl = AppContext.getTableFileControl();
        tableFileControl.updateTOnActToNByTCode(tableNo);
        try {
            if (getOwner() instanceof MainSale) {
                ((MainSale) getOwner()).kichenPrint(tableNo);
            } else {
                AppLogUtil.warn(PaymentDialog.class, "owner is not MainSale, kitchen not printed for FoodCenter");
            }
        } catch (RuntimeException e) {
            // a printer problem must not block the payment: the bill is still saved
            AppLogUtil.log(PaymentDialog.class, "error", e);
            MSG.ERR(this, "พิมพ์ออกครัวไม่สำเร็จ กรุณาตรวจสอบเครื่องพิมพ์ครัว (คิว " + queueNo + ")");
        } finally {
            tableFileControl.updateTOnActToYByTCode(tableNo);
            QueueService.setKitchenQueueNo(0);
        }
    }

    /**
     * FoodCenter: the bill could not be saved after the queue was created and the kitchen printed.
     * Cancel the queue and make the table printable again so a retry creates a fresh queue and ticket.
     */
    private void foodCenterQueueFailed() {
        mysqlConnect.open(this.getClass());
        QueueService.setReceiptQueueNo(0);
        if (!QueueService.isFoodCenter() || foodCenterQueueId <= 0) {
            return;
        }
        int queueNo = QueueService.getQueueNo(foodCenterQueueId);
        QueueService.setStatus(foodCenterQueueId, QueueService.CANCEL);
        QueueMonitor.getInstance().refreshNow();
        foodCenterQueueId = -1;
        mysqlConnect.executeUpdate("update balance set r_kicprint='' where r_table='" + tableNo
                + "' and trantype is null and r_kicprint='P'");
        MSG.ERR(this, "บันทึกบิลไม่สำเร็จ ยกเลิกคิว " + queueNo + " แล้ว\n"
                + "ใบสั่งครัวคิว " + queueNo + " ที่พิมพ์ไปแล้วให้ยกเลิก แล้วกดชำระเงินใหม่อีกครั้ง");
        mysqlConnect.close();
    }

    /** FoodCenter: link the queue to the bill and tell the cashier/customer the queue number. */
    private void foodCenterQueueDone(String billNo) {
        QueueService.setReceiptQueueNo(0);
        if (!QueueService.isFoodCenter() || foodCenterQueueId <= 0) {
            return;
        }
        QueueService.setBillNo(foodCenterQueueId, billNo);
        QueueMonitor.getInstance().refreshNow();
        int queueNo = QueueService.getQueueNo(foodCenterQueueId);
        javax.swing.JOptionPane.showMessageDialog(this,
                "<html><div style='font-family:Tahoma;text-align:center;width:300px'>"
                + "<font size=6>คิวหมายเลข</font><br>"
                + "<font size=20 color='#C84B00'><b>" + queueNo + "</b></font><br>"
                + "<font size=4>ส่งออเดอร์เข้าครัวเรียบร้อยแล้ว</font></div></html>",
                "Queue", javax.swing.JOptionPane.PLAIN_MESSAGE);
    }

    private void kichenPrint() {
        if (QueueService.isFoodCenter()) {
            return; // FoodCenter prints to the kitchen only after payment (foodCenterPrintKitchen)
        }
        PrintSimpleForm printSimpleForm = new PrintSimpleForm();
        String printerName;
        String[] kicMaster = BranchControl.getKicData20();

        BranchBean branchBean = BranchControl.getData();
        String config = branchBean.getSaveOrder();
        if (!config.equals("N")) {
            PublicVar.Branch_Saveorder = config;
        }

        // หาจำนวนปริ้นเตอร์ว่าต้องออกกี่เครื่อง
        MainSaleControl mainSaleControl = AppContext.getMainSaleController();
        if (mainSaleControl.checkCountPrinterTo(tableNo)) {
            if (!PublicVar.Branch_Saveorder.equals("N")) {
                printSimpleForm.KIC_FORM_SaveOrder("", "SaveOrder", tableNo, 0);
            }
        }

        //วนคำสั่งเพื่อพิมพ์ให้ครบทุกครัว
        List<BalanceBean> listToKic = mainSaleControl.getListAllPrintToKic(tableNo);
        for (BalanceBean balanceBean : listToKic) {
            String rKic = balanceBean.getR_Kic();
            if (!rKic.equals("")) {
                int iKic = Integer.parseInt(rKic);
                if (iKic - 1 < 0) {
                    //ถ้าเป็น iKic=0 จะเป็นการไม่กำหนดให้ปริ้นออกครัว
                } else {
                    if (kicMaster[iKic - 1].equals("N")) {
                        //NOT PRINT or Print already
                    } else {
                        printerName = "kic" + rKic;
                        String printerForm = BranchControl.getForm(rKic);
                        if (printerForm.equals("1")) {
                            List<BalanceBean> listBalanceForm = mainSaleControl.printOnlyForm1(tableNo, rKic, balanceBean.getR_ETD(),"POS");
                            printerName = "kic" + rKic;
                            for (BalanceBean balance : listBalanceForm) {
                                String PCode = balance.getR_PluCode();
                                String R_ETD = balance.getR_ETD();
                                if (printerForm.equals("1")) {
                                    if (PublicVar.printkic) {
                                        printSimpleForm.KIC_FORM_1(printerName, tableNo, new String[]{PCode},R_ETD,"POS");
                                    }
                                }
                            }
                        } else if (printerForm.equals("6")) {
                            List<BalanceBean> listBalanceForm = mainSaleControl.printOnlyForm6(tableNo, rKic);
                            for (BalanceBean balance : listBalanceForm) {
                                if (PublicVar.printkic) {
                                    String R_Index = balance.getR_Index();
                                    String R_PLUCODE = balance.getR_PluCode();
                                    double qty = balance.getR_Quan();
                                    double priceTotal = balance.getR_Total();
                                    printSimpleForm.KIC_FORM_6(printerName, tableNo, R_Index, R_PLUCODE, qty, priceTotal);
                                }
                            }
                        } else if (printerForm.equals("3") || printerForm.equals("4") || printerForm.equals("5")) {
                            if (printerForm.equals("3")) {
                                if (PublicVar.printkic) {
                                    String retd = balanceBean.getR_ETD();
                                    printSimpleForm.KIC_FORM_3New(printerName, tableNo, iKic, retd, "", balanceBean.getMacno());
                                    String CheckBillBeforeCash = CONFIG.getP_CheckBillBeforCash();
                                    if (CheckBillBeforeCash.equals("Y")) {
                                        printBillVoidCheck();
                                    }
                                }
                            } else if (printerForm.equals("4")) {
                                if (PublicVar.printkic) {
                                    printSimpleForm.KIC_FORM_4(printerName, tableNo);
                                    printBillVoidCheck();
                                }
                            } else if (printerForm.equals("5")) {
                                if (PublicVar.printkic) {
                                    printSimpleForm.KIC_FORM_5(printerName, tableNo);
                                    printBillVoidCheck();
                                }
                            }

                        } else if (printerForm.equals("7") || printerForm.equals("2")) {
                            if (PublicVar.printkic) {
                                printSimpleForm.KIC_FORM_7(printerName, tableNo);
                                printBillVoidCheck();
                            }
                        } else {
                            printBillVoidCheck();
                            MSG.ERR(this, "ไม่พบฟอร์มปริ้นเตอร์ครัวในระบบที่สามารถใช้งานได้ !!!");
                        }
                    }
                }
            }
        }

        CheckKicPrint();

        //update r_kicprint
        mysqlConnect.open(this.getClass());
        String sql = "update balance "
                + "set r_kicprint='P',"
                + "r_pause='Y' "
                + "where r_table='" + tableNo + "' "
                + "and r_kicprint<>'P' "
                + "and r_printOk='Y' "
                + "and r_kic<>'';";
        mysqlConnect.executeUpdate(sql);
        mysqlConnect.close();
    }

    private void CheckKicPrint() {
        if (checkBillControl.readyToCheckKic(tableNo)) {
            String CheckBillBeforeCash = CONFIG.getP_CheckBillBeforCash();
            if (CheckBillBeforeCash.equals("Y")) {
                printBillVoidCheck();
            }
        }
    }

    private void printBillVoidCheck() {
        if (PublicVar.useprint) {
            if (checkBillControl.readyToPrintVoid(tableNo)) {
                PPrint print = new PPrint();
                print.printVoidBill(tableNo);
            }
        }
    }

    private void processEDC() {
        double tempCreditAmount = Double.parseDouble(PUtility.ConvertReal(txtTotalAmount.getText().replace(",", "")));
        POSHWSetup hw = POSHWSetup.Bean(PublicVar.MACNO);
        if (!hw.getEDCPort().equals("NONE")) {
            try {
                EDCProcessDialog frm = new EDCProcessDialog(new JFrame(), true);
                frm.processEDC(hw.getEDCPort(), tempCreditAmount);
                frm.setVisible(true);

                while (!frm.isProcessFinish()) {
                }
                if (!frm.isProcessError()) {
                    txtCreditNo.setText(frm.getCardCode());
                    txtCreditTrackNo.setText(frm.getAppCode());
                    txtCreditAmount.setText("" + tempCreditAmount);
                    txtCreditNo.setFocusable(false);
                }
            } catch (HeadlessException e) {
                MSG.WAR(this, "มีปัญหาในการติดต่อเครื่องอนุมัติบัตรเครดิต...กรุณาตรวจสอบ");
            }
        }
    }

}
