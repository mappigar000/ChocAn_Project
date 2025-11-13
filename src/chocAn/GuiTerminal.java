// Edited by Jarl Evanson

package chocAn;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import java.time.DateTimeException;
import java.time.LocalDate;

import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Spring;
import javax.swing.SpringLayout;
import javax.swing.SwingConstants;

import dataCenter.Entity;
import dataCenter.Service;
import dataCenter.DataCenter.InvalidServiceCodeException;
import dataCenter.DataCenter.InvalidMemberNumberException;
import dataCenter.DataCenter.InvalidProviderNumberException;
import chocAn.ChocAn.MemberIdValidationStatus;

public class GuiTerminal {
    private ChocAn chocAn;

    private JFrame frame;
    private JPanel workPane;
    private JPanel backPane;

    private JButton backButton;
    private GUIState backState = GUIState.Off;

	public volatile boolean transitioned = false;
	public GUIState state = GUIState.LoginSelection;

    private int providerId = 0; 

    private final static int WINDOW_HEIGHT = 600;
    private final static int WINDOW_WIDTH = 400;

    private final static int BACK_PANE_HEIGHT = 25;
    
	private static enum GUIState {
        Off,
		LoginSelection,

		ManagerLogin,
		ManagerMain,
        ManagerRunMemberReport,
        ManagerRunProviderReport,
        ManagerRunSummaryReport,
        ManagerGenerateEft,

		ProviderLogin,
        ProviderMain,
        ProviderRequestProviderDirectory,
        ProviderValidateMemberId,
        ProviderBillChocAn,
        ProviderViewReport,

        OperatorLogin,
        OperatorMain,
        OperatorAddMember,
        OperatorUpdateMember,
        OperatorDeleteMember,
        OperatorAddProvider,
        OperatorUpdateProvider,
        OperatorDeleteProvider,

        RunMainAccountingProcedure
	}

    volatile int K = 0;

    GuiTerminal(ChocAn chocAn) {
        this.chocAn = chocAn;

        //JFrame.setDefaultLookAndFeelDecorated(true);

		this.frame = new JFrame("ChocAn Terminal");
		this.frame.setPreferredSize(new Dimension(GuiTerminal.WINDOW_WIDTH, GuiTerminal.WINDOW_HEIGHT));
		this.frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.frame.setResizable(false);

        this.frame.addWindowListener(new WindowListener() {
            @Override
            public void windowActivated(WindowEvent arg0) {}

            @Override
            public void windowClosed(WindowEvent arg0) {
                frame.dispose();
            }

            @Override
            public void windowClosing(WindowEvent arg0) {
                state = GUIState.Off;
                transitioned = false;
            }

            @Override
            public void windowDeactivated(WindowEvent arg0) {}

            @Override
            public void windowDeiconified(WindowEvent arg0) {}

            @Override
            public void windowIconified(WindowEvent arg0) {}

            @Override
            public void windowOpened(WindowEvent arg0) {}
        });

        this.frame.getContentPane().setLayout(new SpringLayout());

        this.backPane = new JPanel(new BorderLayout());
		this.backPane.setLayout(new SpringLayout());
        this.backPane.setName("BackPane");

        Dimension backPaneSize = new Dimension(GuiTerminal.WINDOW_WIDTH, GuiTerminal.BACK_PANE_HEIGHT);
        this.backPane.setMinimumSize(backPaneSize);
        this.backPane.setPreferredSize(backPaneSize);
        this.backPane.setMaximumSize(backPaneSize);

        this.backButton = new JButton("Back");
        Dimension backButtonSize = new Dimension(75, GuiTerminal.BACK_PANE_HEIGHT);
        this.backButton.setMinimumSize(backButtonSize);
        this.backButton.setPreferredSize(backButtonSize);
        this.backButton.setMaximumSize(backButtonSize);

        SpringLayout.Constraints backButtonConstraints = ((SpringLayout) this.backPane.getLayout()).getConstraints(this.backButton);
        backButtonConstraints.setX(Spring.constant(0));
        backButtonConstraints.setY(Spring.constant(0));

        this.backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent arg0) {
                if(GuiTerminal.this.state == GUIState.RunMainAccountingProcedure) {
                    for(Component compoenent: GuiTerminal.this.backPane.getComponents()) {
                        if(compoenent.getName() == null) {
                            continue;
                        }

                        if(compoenent.getName().equals("Next")) {
                            ((JPanel) GuiTerminal.this.backPane).remove(compoenent);
                        }
                    }
                }

                GuiTerminal.this.state = GuiTerminal.this.backState;
                GuiTerminal.this.transitioned = true;
            }
        });

        this.backPane.add(this.backButton);

        this.frame.getContentPane().add(this.backPane);

        this.workPane = new JPanel(new BorderLayout());
        this.workPane.setLayout(new SpringLayout());

        Dimension workPaneSize = new Dimension(GuiTerminal.WINDOW_WIDTH, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT);
        this.workPane.setMinimumSize(workPaneSize);
        this.workPane.setPreferredSize(workPaneSize);
        this.workPane.setMaximumSize(workPaneSize);

        SpringLayout.Constraints workPaneConstraints = ((SpringLayout) this.frame.getContentPane().getLayout()).getConstraints(this.workPane);
        workPaneConstraints.setX(Spring.constant(0));
        workPaneConstraints.setY(Spring.height(this.backPane));

        this.frame.getContentPane().add(this.workPane);

        frame.pack();
        frame.repaint();
        frame.setVisible(true);
    }

    public void run() {
        this.setupLoginSelectionPage();

        frame.pack();
        frame.setVisible(true);

        while(this.state != GUIState.Off) {
            if(this.transitioned) {
                this.transitioned = false;
                switch(this.state) {
                    case Off:
                        break;
                    case LoginSelection:
                        this.setupLoginSelectionPage();
                        break;
                    case ManagerLogin:
                    case ProviderLogin:
                    case OperatorLogin:
                        this.setupLoginPage();
                        break;
                    case ManagerMain:
                        this.setupManagerMainPage();
                        break;
                    case ManagerRunMemberReport:
                        this.setupRunMemberReport();
                        break;
                    case ManagerRunProviderReport:
                        this.setupRunProviderReport();
                        break;
                    case ManagerRunSummaryReport:
                        this.setupRunSummaryReport();
                        break;
                    case ProviderMain:
                        this.setupProviderMainPage();
                        break;
                    case ProviderRequestProviderDirectory:
                        this.setupProviderDirectory();
                        break;
                    case ProviderValidateMemberId:
                        this.setupValidateMemberId();
                        break;
                    case ProviderBillChocAn:
                        this.setupBillChocAn();
                        break;
                    case ProviderViewReport:
                        this.setupProviderViewReport();
                        break;
                    case OperatorMain:
                        this.setupOperatorMainPage();
                        break;
                    case OperatorAddMember:
                    case OperatorAddProvider:
                        this.setupAddPage();
                        break;
                    case OperatorUpdateMember:
                    case OperatorUpdateProvider:
                    case OperatorDeleteMember:
                    case OperatorDeleteProvider:
                        this.setupUpdateRemovePage();
                        break;
                    case RunMainAccountingProcedure:
                        this.setupRunMainAccountingProcedure();
                        break;
                    default:
                        this.frame.dispatchEvent(new WindowEvent(this.frame, WindowEvent.WINDOW_CLOSED));
                        throw new IllegalStateException(this.state + " is unimplemented");
                }
            }
        }

        this.frame.dispatchEvent(new WindowEvent(this.frame, WindowEvent.WINDOW_CLOSED));
    }

    private void setupLoginSelectionPage() {
        this.workPane.removeAll();

        this.backState = GUIState.Off;
        this.backButton.setText("Exit");

        JButton managerLogin = this.createMoveButton("Manager Login", GUIState.ManagerLogin, null, 10);
        JButton operatorLogin = this.createMoveButton("Operator Login", GUIState.OperatorLogin, managerLogin, 10);
        JButton providerLogin = this.createMoveButton("Provider Login", GUIState.ProviderLogin, operatorLogin, 10);
        this.createMoveButton("Accounting Procedure", GUIState.RunMainAccountingProcedure, providerLogin, 10);

        this.frame.revalidate();
        this.frame.repaint();
	}

    private void setupLoginPage() {
        this.workPane.removeAll();

        this.backState = GUIState.LoginSelection;
        this.backButton.setText("Back");

        // Initialize UsernameBox
        JTextField usernameBox;
        if(this.state != GUIState.ProviderLogin) {
            usernameBox = this.createTextField("username", "UsernameBox", null, 10);
        } else {
            usernameBox = this.createTextField("providerId", "UsernameBox", null, 10);
        }

        // Initialize PasswordBox
        JTextField passwordBox = new JPasswordField();
        passwordBox.setName("PasswordBox");

        Dimension passwordBoxSize = new Dimension(200, 25);
        passwordBox.setMinimumSize(passwordBoxSize);
        passwordBox.setPreferredSize(passwordBoxSize);
        passwordBox.setMaximumSize(passwordBoxSize);

        this.workPane.add(passwordBox);
        this.setX(passwordBox, 100);
        this.moveBelow(passwordBox, usernameBox, 10);

        // Initialize SubmitButton
        JButton submitButton = new JButton("Submit");
        submitButton.setName("SubmitButton");

        Dimension submitButtonSize = new Dimension(100, 25);
        submitButton.setMinimumSize(submitButtonSize);
        submitButton.setPreferredSize(submitButtonSize);
        submitButton.setMaximumSize(submitButtonSize);

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent arg0) {
                String username = null;
                String password = null;

                JLabel error = null;

                for(Component component: GuiTerminal.this.workPane.getComponents()) {
                    if(component.getName() == null) {
                        continue;
                    }

                    if(component.getName().equals("UsernameBox")) {
                        username = ((JTextField) component).getText();
                    } else if(component.getName().equals("PasswordBox")) {
                        password = ((JTextField) component).getText();
                    } else if(component.getName().equals("LoginError")) {
                        error = (JLabel) component;
                    }
                }

                String[] loginInfo = { "", username, password };
                GUIState potentialNewState;

                switch(state) {
                    case ManagerLogin:
                        loginInfo[0] = "Manager";
                        potentialNewState = GUIState.ManagerMain;
                        break;
                    case ProviderLogin:
                        loginInfo[0] = "Provider";
                        potentialNewState = GUIState.ProviderMain;
                        GuiTerminal.this.providerId = Integer.parseInt(username);
                        break;
                    case OperatorLogin:
                        loginInfo[0] = "Operator";
                        potentialNewState = GUIState.OperatorMain;
                        break;
                    default:
                        throw new IllegalStateException();
                }

                boolean authenticated;

                try {
                    authenticated = GuiTerminal.this.chocAn.authenticate(loginInfo);
                } catch(IllegalArgumentException e) {
                    authenticated = false;
                }

                if(!authenticated) {
                    error.setVisible(true);
                    return;
                } else {
                    error.setVisible(false);
                    GuiTerminal.this.state = potentialNewState;
                    GuiTerminal.this.transitioned = true;
                }
            }
        });

        this.workPane.add(submitButton);
        this.setX(submitButton, 150);
        this.moveBelow(submitButton, passwordBox, 10);

        // Initialize LoginError
        JLabel loginError = this.createLabel("LoginError", submitButton, 10);
        loginError.setText("username or password is invalid");
        loginError.setForeground(new Color(255, 0, 0));
        loginError.setVisible(false);

		this.workPane.revalidate();
        this.frame.repaint();
    }

    private void setupManagerMainPage() {
        this.workPane.removeAll();

        this.backState = GUIState.LoginSelection;
        this.backButton.setText("Back");

        JButton managerLogin = this.createMoveButton("Run Member Report", GUIState.ManagerRunMemberReport, null, 10);
        JButton operatorLogin = this.createMoveButton("Run Provider Report", GUIState.ManagerRunProviderReport, managerLogin, 10);
        JButton providerLogin = this.createMoveButton("Run Summary Report", GUIState.ManagerRunSummaryReport, operatorLogin, 10);
        this.createMoveButton("Generate EFT", GUIState.ManagerGenerateEft, providerLogin, 10);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private void setupRunMemberReport() {
        this.workPane.removeAll();

        this.backState = GUIState.ManagerMain;
        this.backButton.setText("Back");

        JTextField memberIdBox = this.createTextField("Member Number", "MemberIdBox", null, 10);
        
        JPanel viewportPanel = new JPanel(new SpringLayout());
        viewportPanel.setPreferredSize(new Dimension(400, 600));
        viewportPanel.setAutoscrolls(true);

        JScrollPane scrollPane = new JScrollPane(viewportPanel);
        scrollPane.setName("ScrollPane");
        scrollPane.setPreferredSize(new Dimension(400, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVisible(false);

        this.workPane.add(scrollPane);

        JButton submitButton = new JButton("Submit");
        submitButton.setName("SubmitButton");

        Dimension submitButtonSize = new Dimension(100, 25);
        submitButton.setMinimumSize(submitButtonSize);
        submitButton.setPreferredSize(submitButtonSize);
        submitButton.setMaximumSize(submitButtonSize);

        submitButton.addActionListener(new ActionListener() {
            private Status status = Status.Start;

            private JButton self = null;
            private JTextField memberIdBox = null;
            private JLabel display = null;

            private JPanel inner = viewportPanel;
            private JScrollPane scroll = scrollPane;

            enum Status {
                Start,
                InputMemberId,
                Exit,
            }

            @Override
            public void actionPerformed(ActionEvent arg0) {
                if(this.status == Status.Start) {
                    for(Component component: GuiTerminal.this.workPane.getComponents()) {
                        if(component.getName() == null) {
                            continue;
                        }

                        if(component.getName().equals("SubmitButton")) {
                            this.self = (JButton) component;
                        } else if(component.getName().equals("MemberIdBox")) {
                            this.memberIdBox = (JTextField) component;
                        } else if(component.getName().equals("Display")) {
                            this.display = (JLabel) component;
                        }
                    }

                    this.status = Status.InputMemberId;
                }

                switch(this.status) {
                    case InputMemberId:
                        try {
                            this.memberIdBox.setVisible(false);
                            this.self.setVisible(false);

                            int id = Integer.parseInt(this.memberIdBox.getText());

                            MemberReport memberReport = GuiTerminal.this.chocAn.runMemberReport(id);
                            GuiTerminal.formatMemberReport(this.inner, memberReport);
                            
                            scroll.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        } catch(NumberFormatException | InvalidMemberNumberException e) {
                            this.display.setText("Invalid Member Number");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            this.memberIdBox.setVisible(true);
                            this.self.setVisible(true);

                            GuiTerminal.this.moveBelow(this.display, this.self, 10);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        }
                    default:
                        throw new RuntimeException("Unimplemented");
                }
            }
        });
        this.workPane.add(submitButton);
        this.setX(submitButton, 150);
        this.moveBelow(submitButton, memberIdBox, 10);

        this.createLabel("Display", submitButton, 10);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private static void formatMemberReport(JPanel viewportPanel, MemberReport report) {
        int verticalSpace = 0;

        JLabel memberName = GuiTerminal.createLabel(viewportPanel, null, null, 3);
        memberName.setText("Member Name: " + report.member.name);
        memberName.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel memberId = GuiTerminal.createLabel(viewportPanel, null, memberName, 0);
        memberId.setText("Member Number: " + report.member.number);
        memberId.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel memberStreetAddress = GuiTerminal.createLabel(viewportPanel, null, memberId, 0);
        memberStreetAddress.setText("Member Street Address: " + report.member.streetAddress);
        memberStreetAddress.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel memberCity = GuiTerminal.createLabel(viewportPanel, null, memberStreetAddress, 0);
        memberCity.setText("Member City: " + report.member.city);
        memberCity.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel memberState = GuiTerminal.createLabel(viewportPanel, null, memberCity, 0);
        memberState.setText("Member State: " + report.member.state);
        memberState.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;
                            
        JLabel memberZipcode = GuiTerminal.createLabel(viewportPanel, null, memberState, 0);
        memberZipcode.setText("Member Zipcode: " + report.member.zipcode);
        memberZipcode.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel hidden = GuiTerminal.createLabel(viewportPanel, null, memberZipcode, 0);
        hidden.setVisible(false);
        verticalSpace += 25;

        JComponent last = hidden;

        for(MemberReport.UtilizedService service: report.utilizedServices) {
            JLabel header = GuiTerminal.createLabel(viewportPanel, null, last, 0);
            header.setText("Service Provided: ");
            header.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel dateofService = GuiTerminal.createLabel(viewportPanel, null, header, 0);
            dateofService.setText("    Date of Service: " + service.dateOfService);
            dateofService.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel providerName = GuiTerminal.createLabel(viewportPanel, null, dateofService, 0);
            providerName.setText("    Provider Name: " + service.providerName);
            providerName.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel serviceName = GuiTerminal.createLabel(viewportPanel, null, providerName, 0);
            serviceName.setText("    Service Provided: " + service.serviceName);
            serviceName.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            last = serviceName;
        }

        viewportPanel.setPreferredSize(new Dimension(400, verticalSpace + 100));
    }

    private void setupRunProviderReport() {
        this.workPane.removeAll();

        this.backState = GUIState.ManagerMain;
        this.backButton.setText("Back");

        JTextField providerIdBox = this.createTextField("Provider Number", "ProviderIdBox", null, 10);
        
        JPanel viewportPanel = new JPanel(new SpringLayout());
        viewportPanel.setPreferredSize(new Dimension(400, 600));
        viewportPanel.setAutoscrolls(true);

        JScrollPane scrollPane = new JScrollPane(viewportPanel);
        scrollPane.setName("ScrollPane");
        scrollPane.setPreferredSize(new Dimension(400, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVisible(false);

        this.workPane.add(scrollPane);

        JButton submitButton = new JButton("Submit");
        submitButton.setName("SubmitButton");

        Dimension submitButtonSize = new Dimension(100, 25);
        submitButton.setMinimumSize(submitButtonSize);
        submitButton.setPreferredSize(submitButtonSize);
        submitButton.setMaximumSize(submitButtonSize);

        submitButton.addActionListener(new ActionListener() {
            private Status status = Status.Start;

            private JButton self = null;
            private JTextField providerIdBox = null;
            private JLabel display = null;

            private JPanel inner = viewportPanel;
            private JScrollPane scroll = scrollPane;

            enum Status {
                Start,
                InputProviderNumber,
                Exit,
            }

            @Override
            public void actionPerformed(ActionEvent arg0) {
                if(this.status == Status.Start) {
                    for(Component component: GuiTerminal.this.workPane.getComponents()) {
                        if(component.getName() == null) {
                            continue;
                        }

                        if(component.getName().equals("SubmitButton")) {
                            this.self = (JButton) component;
                        } else if(component.getName().equals("ProviderIdBox")) {
                            this.providerIdBox = (JTextField) component;
                        } else if(component.getName().equals("Display")) {
                            this.display = (JLabel) component;
                        }
                    }

                    this.status = Status.InputProviderNumber;
                }

                switch(this.status) {
                    case InputProviderNumber:
                        try {
                            this.providerIdBox.setVisible(false);
                            this.self.setVisible(false);

                            int number = Integer.parseInt(this.providerIdBox.getText());

                            ProviderReport providerReport = GuiTerminal.this.chocAn.runProviderReport(number);
                            GuiTerminal.formatProviderReport(this.inner, providerReport);

                            scroll.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        } catch(NumberFormatException | InvalidProviderNumberException e) {
                            this.display.setText("Invalid Member Number");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            this.providerIdBox.setVisible(true);
                            this.self.setVisible(true);

                            GuiTerminal.this.moveBelow(this.display, this.self, 10);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        }
                    default:
                        throw new RuntimeException("Unimplemented");
                }
            }
        });
        this.workPane.add(submitButton);
        this.setX(submitButton, 150);
        this.moveBelow(submitButton, providerIdBox, 10);

        this.createLabel("Display", submitButton, 10);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private static void formatProviderReport(JPanel viewportPane, ProviderReport report) {
        int verticalSpace = 0;

        JLabel providerName = GuiTerminal.createLabel(viewportPane, null, null, 3);
        providerName.setText("Provider Name: " + report.provider.name);
        providerName.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel providerId = GuiTerminal.createLabel(viewportPane, null, providerName, 0);
        providerId.setText("Provider Number: " + report.provider.number);
        providerId.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel providerStreetAddress = GuiTerminal.createLabel(viewportPane, null, providerId, 0);
        providerStreetAddress.setText("Provider Street Address: " + report.provider.streetAddress);
        providerStreetAddress.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel providerCity = GuiTerminal.createLabel(viewportPane, null, providerStreetAddress, 0);
        providerCity.setText("Provider City: " + report.provider.city);
        providerCity.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel providerState = GuiTerminal.createLabel(viewportPane, null, providerCity, 0);
        providerState.setText("Provider State: " + report.provider.state);
        providerState.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;
                            
        JLabel providerZipcode = GuiTerminal.createLabel(viewportPane, null, providerState, 0);
        providerZipcode.setText("Provider Zipcode: " + report.provider.zipcode);
        providerZipcode.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel hidden1 = GuiTerminal.createLabel(viewportPane, null, providerZipcode, 0);
        hidden1.setVisible(false);
        verticalSpace += 25;

        JComponent last = hidden1;

        for(ProviderReport.ProvidedService service: report.providedServices) {
            JLabel header = GuiTerminal.createLabel(viewportPane, null, last, 0);
            header.setText("Service Provided: ");
            header.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel dateofService = GuiTerminal.createLabel(viewportPane, null, header, 0);
            dateofService.setText("    Date of Service: " + service.dateOfService);
            dateofService.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel dateTimeOfSave = GuiTerminal.createLabel(viewportPane, null, dateofService, 0);
            dateTimeOfSave.setText("    Recieved at: " + service.dateTimeOfSave);
            dateTimeOfSave.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel memberName = GuiTerminal.createLabel(viewportPane, null, dateTimeOfSave, 0);
            memberName.setText("    Date of Service: " + service.memberName);
            memberName.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel memberNumber = GuiTerminal.createLabel(viewportPane, null, memberName, 0);
            memberNumber.setText("    Provider Name: " + service.memberNumber);
            memberNumber.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel serviceCode = GuiTerminal.createLabel(viewportPane, null, memberNumber, 0);
            serviceCode.setText("    Service Code: " + service.serviceCode);
            serviceCode.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel fee = GuiTerminal.createLabel(viewportPane, null, serviceCode, 0);
            fee.setText("    Fee: $" + service.fee);
            fee.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            last = fee;
        }

        JLabel hidden2 = GuiTerminal.createLabel(viewportPane, null, last, 0);
        hidden2.setVisible(false);
        verticalSpace += 25;

        JLabel totalConsulations = GuiTerminal.createLabel(viewportPane, null, hidden2, 0);
        totalConsulations.setText("Total Consulations: " + report.totalConsultations);
        totalConsulations.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel totalFee = GuiTerminal.createLabel(viewportPane, null, totalConsulations, 0);
        totalFee.setText("Total Fee: $" + report.totalFee);
        totalFee.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        viewportPane.setPreferredSize(new Dimension(400, verticalSpace + 100));
    }

    private void setupRunSummaryReport() {
        this.workPane.removeAll();

        this.backState = GUIState.ManagerMain;
        this.backButton.setText("Back");
        
        JPanel viewportPanel = new JPanel(new SpringLayout());
        viewportPanel.setPreferredSize(new Dimension(400, 600));
        viewportPanel.setAutoscrolls(true);

        JScrollPane scrollPane = new JScrollPane(viewportPanel);
        scrollPane.setName("ScrollPane");
        scrollPane.setPreferredSize(new Dimension(400, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        this.workPane.add(scrollPane);

        SummaryReport report = this.chocAn.runSummaryReport();

        GuiTerminal.formatSummaryReport(viewportPanel, report);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private static void formatSummaryReport(JPanel viewportPanel, SummaryReport report) {
        JComponent last = null;
        int verticalSpace = 0;

        for(SummaryReport.ProviderData providerData: report.providerData) {
            JLabel providerName = GuiTerminal.createLabel(viewportPanel, null, last, 0);
            providerName.setText(providerData.providerName + ": " + providerData.providerNumber);
            providerName.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel consultations = GuiTerminal.createLabel(viewportPanel, null, providerName, 0);
            consultations.setText("    Consultations: " + providerData.consulationCount);
            consultations.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel totalFees = GuiTerminal.createLabel(viewportPanel, null, consultations, 0);
            totalFees.setText("    Total Fees: $" + providerData.totalFees);
            totalFees.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            last = totalFees;
        }

        JLabel totalUniqueProviders = GuiTerminal.createLabel(viewportPanel, null, last, 0);
        totalUniqueProviders.setText("Total Unique Providers: " + report.totalUniqueProviders);
        totalUniqueProviders.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel totalConsultations = GuiTerminal.createLabel(viewportPanel, null, totalUniqueProviders, 0);
        totalConsultations.setText("Total Consultations: " + report.totalConsultations);
        totalConsultations.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        JLabel overallFee = GuiTerminal.createLabel(viewportPanel, null, totalConsultations, 0);
        overallFee.setText("Overall Fee: $" + report.overallFee);
        overallFee.setHorizontalAlignment(JLabel.LEFT);
        verticalSpace += 25;

        viewportPanel.setPreferredSize(new Dimension(400, verticalSpace + 100));
    }

    private void setupOperatorMainPage() {
        this.workPane.removeAll();

        this.backState = GUIState.LoginSelection;
        this.backButton.setText("Back");

        JButton addMember = this.createMoveButton("Add Member", GUIState.OperatorAddMember, null, 10);
        JButton updateMember = this.createMoveButton("Update Member", GUIState.OperatorUpdateMember, addMember, 10);
        JButton deleteMember = this.createMoveButton("Delete Member", GUIState.OperatorDeleteMember, updateMember, 10);

        JButton addProvider = this.createMoveButton("Add Provider", GUIState.OperatorAddProvider, deleteMember, 10);
        JButton updateProvider = this.createMoveButton("Update Provider", GUIState.OperatorUpdateProvider, addProvider, 10);
        this.createMoveButton("Delete Provider", GUIState.OperatorDeleteProvider, updateProvider, 10);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private void setupAddPage() {
        this.workPane.removeAll();

        this.backState = GUIState.OperatorMain;
        this.backButton.setText("Back");

        JTextField nameBox = this.createTextField("Name", "NameBox", null, 0);
        JTextField streetAddressBox = this.createTextField("Street Address", "StreetAddressBox", nameBox, 10);
        JTextField cityBox = this.createTextField("City", "CityBox", streetAddressBox, 10);
        JTextField stateBox = this.createTextField("State", "StateBox", cityBox, 10);
        JTextField zipcodeBox = this.createTextField("Zipcode", "ZipcodeBox", stateBox, 10);
        
        JButton submitButton = new JButton("Submit");
        submitButton.setName("SubmitButton");

        Dimension submitButtonSize = new Dimension(100, 25);
        submitButton.setMinimumSize(submitButtonSize);
        submitButton.setPreferredSize(submitButtonSize);
        submitButton.setMaximumSize(submitButtonSize);

        submitButton.addActionListener(new ActionListener() {
            private JButton self = null;
            private JTextField nameBox = null;
            private JTextField streetAddressBox = null;
            private JTextField cityBox = null;
            private JTextField stateBox = null;
            private JTextField zipcodeBox = null;
            private JLabel display = null;

            private SubmitStatus status = SubmitStatus.Start;

            enum SubmitStatus {
                Start,
                Verify,
                Submit,
                Okay,
            }

            @Override
            public void actionPerformed(ActionEvent arg0) {
                if(this.status == SubmitStatus.Start) {
                    for(Component component: GuiTerminal.this.workPane.getComponents()) {
                        if(component.getName() == null) {
                            continue;
                        }

                        if(component.getName().equals("SubmitButton")) {
                            this.self = (JButton) component;
                        } else if(component.getName().equals("NameBox")) {
                            this.nameBox = (JTextField) component;
                        } else if(component.getName().equals("StreetAddressBox")) {
                            this.streetAddressBox = (JTextField) component;
                        } else if(component.getName().equals("CityBox")) {
                            this.cityBox = (JTextField) component;
                        } else if(component.getName().equals("StateBox")) {
                            this.stateBox = (JTextField) component;
                        } else if(component.getName().equals("ZipcodeBox")) {
                            this.zipcodeBox = (JTextField) component;
                        } else if(component.getName().equals("Display")) {
                            this.display = (JLabel) component;
                        }
                    }

                    this.status = SubmitStatus.Verify;
                }
                
                switch(this.status) {
                    case Verify:
                        if(!EntryFocusListener.findEntryFocusListener(this.nameBox.getFocusListeners()).userData || this.nameBox.getText().equals("")) {
                            this.display.setText("Name must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.streetAddressBox.getFocusListeners()).userData || this.streetAddressBox.getText().equals("")) {
                            this.display.setText("Street address must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.cityBox.getFocusListeners()).userData || this.cityBox.getText().equals("")) {
                            this.display.setText("City must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.stateBox.getFocusListeners()).userData || this.stateBox.getText().equals("")) {
                            this.display.setText("State must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.zipcodeBox.getFocusListeners()).userData || this.zipcodeBox.getText().equals("")) {
                            this.display.setText("Zipcode must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        try {
                            Integer.parseInt(this.zipcodeBox.getText());
                            if(this.zipcodeBox.getText().length() > 5) {
                                throw new NumberFormatException();
                            }
                        } catch(NumberFormatException e) {
                            this.display.setText("Zipcode must be less than or equal to 5 digits");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        }

                        this.self.setText("Verify");

                        this.display.setText("Verify the entered data is correct");
                        this.display.setForeground(new Color(0, 0, 0));
                        this.display.setVisible(true);

                        this.nameBox.setEditable(false);
                        this.streetAddressBox.setEditable(false);
                        this.cityBox.setEditable(false);
                        this.stateBox.setEditable(false);
                        this.zipcodeBox.setEditable(false);

                        GuiTerminal.this.frame.revalidate();
                        GuiTerminal.this.frame.repaint();

                        this.status = SubmitStatus.Submit;
                        break;
                    case Submit:
                        try {
                            if(GuiTerminal.this.state == GUIState.OperatorAddMember) {
                                int memberNumber = GuiTerminal.this.chocAn.addMember(this.nameBox.getText(), this.streetAddressBox.getText(), this.cityBox.getText(), this.stateBox.getText(), Integer.parseInt(this.zipcodeBox.getText()));

                                this.display.setText("Member number is " + memberNumber);
                            } else {
                                int providerNumber = GuiTerminal.this.chocAn.addProvider(this.nameBox.getText(), this.streetAddressBox.getText(), this.cityBox.getText(), this.stateBox.getText(), Integer.parseInt(this.zipcodeBox.getText()));

                                this.display.setText("Provider number is " + providerNumber);
                            }

                            this.self.setText("Okay");

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            this.status = SubmitStatus.Okay;
                            break;
                        } catch(NumberFormatException e) {
                            throw new IllegalStateException();
                        }
                    case Okay:
                        GuiTerminal.this.state = GUIState.OperatorMain;
                        GuiTerminal.this.transitioned = true;
                        break;
                    default:
                        throw new RuntimeException("Todo");
                }
            }
        });

        this.workPane.add(submitButton);
        this.setX(submitButton, 150);
        this.moveBelow(submitButton, zipcodeBox, 10);

        JLabel display = this.createLabel("Display", submitButton, 10);
        display.setVisible(false);

        frame.revalidate();
        frame.repaint();
    }

    private void setupUpdateRemovePage() {
        this.workPane.removeAll();

        this.backState = GUIState.OperatorMain;
        this.backButton.setText("Back");

        JTextField idBox;
        if(this.state == GUIState.OperatorUpdateMember || this.state == GUIState.OperatorDeleteMember) {
            idBox = this.createTextField("Member Number", "IdBox", null, 10);
        } else {
            idBox = this.createTextField("Provider Number", "IdBox", null, 10);
        }

        JButton submitButton = new JButton("Submit");
        submitButton.setName("SubmitButton");

        Dimension submitButtonSize = new Dimension(100, 25);
        submitButton.setMinimumSize(submitButtonSize);
        submitButton.setPreferredSize(submitButtonSize);
        submitButton.setMaximumSize(submitButtonSize);

        submitButton.addActionListener(new ActionListener() {
            private JButton self = null;
            private JTextField idBox = null;
            private JTextField nameBox = null;
            private JTextField streetAddressBox = null;
            private JTextField cityBox = null;
            private JTextField stateBox = null;
            private JTextField zipcodeBox = null;
            private JLabel display = null;

            private SubmitStatus status = SubmitStatus.Start;

            enum SubmitStatus {
                Start,
                InputId,
                Verify,
                Submit,
            }

            @Override
            public void actionPerformed(ActionEvent arg0) {
                if(this.status == SubmitStatus.Start) {
                    for(Component component: GuiTerminal.this.workPane.getComponents()) {
                        if(component.getName() == null) {
                            continue;
                        }

                        if(component.getName().equals("SubmitButton")) {
                            this.self = (JButton) component;
                        } else if(component.getName().equals("IdBox")) {
                            this.idBox = (JTextField) component;
                        } else if(component.getName().equals("NameBox")) {
                            this.nameBox = (JTextField) component;
                        } else if(component.getName().equals("StreetAddressBox")) {
                            this.streetAddressBox = (JTextField) component;
                        } else if(component.getName().equals("CityBox")) {
                            this.cityBox = (JTextField) component;
                        } else if(component.getName().equals("StateBox")) {
                            this.stateBox = (JTextField) component;
                        } else if(component.getName().equals("ZipcodeBox")) {
                            this.zipcodeBox = (JTextField) component;
                        } else if(component.getName().equals("Display")) {
                            this.display = (JLabel) component;
                        }
                    }

                    this.status = SubmitStatus.InputId;
                }
                
                switch(this.status) {
                    case InputId:
                        Entity entity = null;

                        try {
                            int id = Integer.parseInt(this.idBox.getText());

                            if(state == GUIState.OperatorUpdateMember || state == GUIState.OperatorDeleteMember) {
                                entity = chocAn.lookupMember(id);
                            } else {
                                entity = chocAn.lookupProvider(id);
                            }
                        } catch(NumberFormatException | InvalidMemberNumberException | InvalidProviderNumberException e) {
                            GuiTerminal.this.moveBelow(this.display, this.self, 10);

                            this.display.setText("Invalid Number");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            return;
                        }

                        this.idBox.setEditable(false);
                        
                        this.nameBox.setText(entity.name);
                        this.nameBox.setVisible(true);

                        this.streetAddressBox.setText(entity.streetAddress);
                        this.streetAddressBox.setVisible(true);

                        this.cityBox.setText(entity.city);
                        this.cityBox.setVisible(true);

                        this.stateBox.setText(entity.state);
                        this.stateBox.setVisible(true);

                        this.zipcodeBox.setText(Integer.toString(entity.zipcode));
                        this.zipcodeBox.setVisible(true);

                        GuiTerminal.this.moveBelow(this.self, this.zipcodeBox, 10);

                        if(state == GUIState.OperatorUpdateMember || state == GUIState.OperatorUpdateProvider) {
                            this.display.setVisible(false);

                            EntryFocusListener.findEntryFocusListener(this.nameBox.getFocusListeners()).userData = true;
                            EntryFocusListener.findEntryFocusListener(this.streetAddressBox.getFocusListeners()).userData = true;
                            EntryFocusListener.findEntryFocusListener(this.cityBox.getFocusListeners()).userData = true;
                            EntryFocusListener.findEntryFocusListener(this.stateBox.getFocusListeners()).userData = true;
                            EntryFocusListener.findEntryFocusListener(this.zipcodeBox.getFocusListeners()).userData = true;

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            this.status = SubmitStatus.Verify;
                            return;
                        } else {
                            this.display.setVisible(false);

                            this.nameBox.setEditable(false);
                            this.streetAddressBox.setEditable(false);
                            this.cityBox.setEditable(false);
                            this.stateBox.setEditable(false);
                            this.zipcodeBox.setEditable(false);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            this.status = SubmitStatus.Submit;
                            return;
                        }
                    case Verify:
                        GuiTerminal.this.moveBelow(this.display, this.self, 10);
                        if(!EntryFocusListener.findEntryFocusListener(this.nameBox.getFocusListeners()).userData || this.nameBox.getText().equals("")) {
                            this.display.setText("Name must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.streetAddressBox.getFocusListeners()).userData || this.streetAddressBox.getText().equals("")) {
                            this.display.setText("Street address must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.cityBox.getFocusListeners()).userData || this.cityBox.getText().equals("")) {
                            this.display.setText("City must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.stateBox.getFocusListeners()).userData || this.stateBox.getText().equals("")) {
                            this.display.setText("State must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        if(!EntryFocusListener.findEntryFocusListener(this.zipcodeBox.getFocusListeners()).userData || this.zipcodeBox.getText().equals("")) {
                            this.display.setText("Zipcode must be non-empty");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();;
                            return;
                        }

                        try {
                            Integer.parseInt(this.zipcodeBox.getText());
                            if(this.zipcodeBox.getText().length() > 5) {
                                throw new NumberFormatException();
                            }
                        } catch(NumberFormatException e) {
                            this.display.setText("Zipcode must be less than or equal to 5 digits");
                            this.display.setForeground(new Color(255, 0, 0));
                            this.display.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        }

                        this.self.setText("Submit");

                        this.display.setText("Verify the entered data is correct");
                        this.display.setForeground(new Color(0, 0, 0));
                        this.display.setVisible(true);

                        this.nameBox.setEditable(false);
                        this.streetAddressBox.setEditable(false);
                        this.cityBox.setEditable(false);
                        this.stateBox.setEditable(false);
                        this.zipcodeBox.setEditable(false);

                        GuiTerminal.this.frame.revalidate();
                        GuiTerminal.this.frame.repaint();

                        this.status = SubmitStatus.Submit;
                        break;
                    case Submit:
                        try {
                            switch(GuiTerminal.this.state) {
                                case OperatorUpdateMember:
                                    GuiTerminal.this.chocAn.updateMember(
                                        Integer.parseInt(this.idBox.getText()),
                                        this.nameBox.getText(), 
                                        this.streetAddressBox.getText(), 
                                        this.cityBox.getText(), 
                                        this.stateBox.getText(), 
                                        Integer.parseInt(this.zipcodeBox.getText())
                                    );
                                    break;
                                case OperatorDeleteMember:
                                    GuiTerminal.this.chocAn.deleteMember(Integer.parseInt(this.idBox.getText()));
                                    break;
                                case OperatorUpdateProvider:
                                    GuiTerminal.this.chocAn.updateProvider(
                                        Integer.parseInt(this.idBox.getText()),
                                        this.nameBox.getText(), 
                                        this.streetAddressBox.getText(), 
                                        this.cityBox.getText(), 
                                        this.stateBox.getText(), 
                                        Integer.parseInt(this.zipcodeBox.getText())
                                    );
                                    break;
                                case OperatorDeleteProvider:
                                    GuiTerminal.this.chocAn.deleteProvider(Integer.parseInt(this.idBox.getText()));
                                    break;
                                default:
                                    throw new IllegalStateException();
                            }

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            GuiTerminal.this.state = GUIState.OperatorMain;
                            GuiTerminal.this.transitioned = true;
                            return;
                        } catch(NumberFormatException | InvalidMemberNumberException | InvalidProviderNumberException e) {
                            throw new IllegalStateException(e);
                        }
                    default:
                        throw new IllegalStateException();
                }
            }
        });

        this.workPane.add(submitButton);
        this.setX(submitButton, 150);
        this.moveBelow(submitButton, idBox, 10);

        JTextField nameBox = this.createTextField("Name", "NameBox", idBox, 10);
        JTextField streetAddressBox = this.createTextField("Street Address", "StreetAddressBox", nameBox, 10);
        JTextField cityBox = this.createTextField("City", "CityBox", streetAddressBox, 10);
        JTextField stateBox = this.createTextField("State", "StateBox", cityBox, 10);
        JTextField zipcodeBox = this.createTextField("Zipcode", "ZipcodeBox", stateBox, 10);

        nameBox.setVisible(false);
        streetAddressBox.setVisible(false);
        cityBox.setVisible(false);
        stateBox.setVisible(false);
        zipcodeBox.setVisible(false);

        JLabel display = this.createLabel("Display", submitButton, 10);
        display.setVisible(false);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private void setupProviderMainPage() {
        this.workPane.removeAll();

        this.backState = GUIState.LoginSelection;
        this.backButton.setText("Back");

        JButton requestProviderDirectory = this.createMoveButton("Request Provider Directory", GUIState.ProviderRequestProviderDirectory, null, 10);
        JButton validateMemberId = this.createMoveButton("Validate Member Number", GUIState.ProviderValidateMemberId, requestProviderDirectory, 10);
        JButton billChocAn = this.createMoveButton("Bill ChocAn", GUIState.ProviderBillChocAn, validateMemberId, 10);
        this.createMoveButton("View Report", GUIState.ProviderViewReport, billChocAn, 10);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private void setupProviderDirectory() {
        this.workPane.removeAll();

        this.backState = GUIState.ProviderMain;
        this.backButton.setText("Back");

        JPanel viewportPanel = new JPanel(new SpringLayout());
        viewportPanel.setPreferredSize(new Dimension(400, 600));
        viewportPanel.setAutoscrolls(true);

        JScrollPane scrollPane = new JScrollPane(viewportPanel);
        scrollPane.setName("ScrollPane");
        scrollPane.setPreferredSize(new Dimension(400, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        this.workPane.add(scrollPane);

        JComponent last = null;
        int verticalSpace = 0;

        for(Service service: this.chocAn.requestProviderDirectory()) {
            JLabel serviceName = GuiTerminal.createLabel(viewportPanel, null, last, 3);
            serviceName.setText(service.serviceName + ": " + service.code);
            serviceName.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            JLabel serviceFee = GuiTerminal.createLabel(viewportPanel, null, serviceName, 0);
            serviceFee.setText("    Fee: " + service.fee);
            serviceFee.setHorizontalAlignment(JLabel.LEFT);
            verticalSpace += 25;

            last = serviceFee;
        }
        
        viewportPanel.setPreferredSize(new Dimension(400, verticalSpace + 100));

        this.frame.revalidate();
        this.frame.repaint();
    }

    private void setupValidateMemberId() {
        this.workPane.removeAll();

        this.backState = GUIState.ProviderMain;
        this.backButton.setText("Back");

        JTextField memberIdBox = this.createTextField("Member Number", "MemberIdBox", null, 10);

        JButton verifyButton = new JButton("Verify");

        Dimension verifyButtonSize = new Dimension(100, 25);
        verifyButton.setMinimumSize(verifyButtonSize);
        verifyButton.setPreferredSize(verifyButtonSize);
        verifyButton.setMaximumSize(verifyButtonSize);

        verifyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent arg0) {
                int memberId = 0;

                JLabel display = null;

                for(Component component: GuiTerminal.this.workPane.getComponents()) {
                    if(component.getName() == null) {
                        continue;
                    }

                    if(component.getName().equals("MemberIdBox")) {
                        try {
                            memberId = Integer.parseInt(((JTextField) component).getText());
                        } catch(NumberFormatException e) {}
                    } else if(component.getName().equals("Display")) {
                        display = (JLabel) component;
                    }
                }

                switch(GuiTerminal.this.chocAn.validateMemberId(memberId)) {
                    case InvalidId:
                        display.setText("Invalid Number");
                        display.setForeground(new Color(255, 0, 0));
                        display.setVisible(true);
                        break;
                    case Suspended:
                        display.setText("Suspended");
                        display.setForeground(new Color(255, 0, 0));
                        display.setVisible(true);
                        break;
                    case Valid:
                        display.setText("Validated");
                        display.setForeground(new Color(0, 0, 0));
                        display.setVisible(true);
                        break;
                    default:
                        break;
                }
            }
        });

        this.workPane.add(verifyButton);
        this.setX(verifyButton, 150);
        this.moveBelow(verifyButton, memberIdBox, 10);

        JLabel display = this.createLabel("Display", verifyButton, 10);
        display.setVisible(false);

        frame.revalidate();
        frame.repaint();
    }

    private void setupBillChocAn() {
        this.workPane.removeAll();

        this.backState = GUIState.ProviderMain;
        this.backButton.setText("Back");

        JTextField memberIdBox = this.createTextField("Member Number", "MemberIdBox", null, 10);

        JButton submitButton = new JButton("Verify");
        submitButton.setName("SubmitButton");

        Dimension submitButtonSize = new Dimension(100, 25);
        submitButton.setMinimumSize(submitButtonSize);
        submitButton.setPreferredSize(submitButtonSize);
        submitButton.setMaximumSize(submitButtonSize);

        submitButton.addActionListener(new ActionListener() {
            enum BillStatus {
                Start,
                VerifyMember,
                InputDate,
                InputServiceCode,
                VerifyServiceCode,
                InputComments
            }

            private BillStatus status = BillStatus.Start;
            private int memberId = 0;

            private int day = 0;
            private int month = 0;
            private int year = 0;

            private int serviceCode = 0;

            private JButton self = null;

            private JTextField memberIdBox = null;
            private JTextField dateBox = null;
            private JTextField serviceCodeBox = null;
            private JTextField commentBox = null;

            private JLabel memberIdValidationStatusDisplay = null;
            private JLabel errorDisplay = null;

            @Override
            public void actionPerformed(ActionEvent arg0) {
                if(this.status == BillStatus.Start) {
                    for(Component component: GuiTerminal.this.workPane.getComponents()) {
                        if(component == null) {
                            continue;
                        }

                        if(component.getName().equals("MemberIdBox")) {
                            this.memberIdBox = (JTextField) component;
                        } else if(component.getName().equals("SubmitButton")) {
                            this.self = (JButton) component;
                        } else if(component.getName().equals("MemberIdValidationStatusDisplay")) {
                            this.memberIdValidationStatusDisplay = (JLabel) component;
                        } else if(component.getName().equals("DateBox")) {
                            this.dateBox = (JTextField) component;
                        } else if(component.getName().equals("ServiceCodeBox")) {
                            this.serviceCodeBox = (JTextField) component;
                        } else if(component.getName().equals("CommentBox")) {
                            this.commentBox = (JTextField) component;
                        } else if(component.getName().equals("ErrorDisplay")) {
                            this.errorDisplay = (JLabel) component;
                        }
                    }

                    this.status = BillStatus.VerifyMember;
                }

                GuiTerminal.this.moveBelow(this.errorDisplay, this.self, 10);

                switch(this.status) {
                    case VerifyMember:
                        MemberIdValidationStatus validationStatus;
                        try {
                            this.memberId = Integer.parseInt(this.memberIdBox.getText());
                            validationStatus = GuiTerminal.this.chocAn.validateMemberId(this.memberId);
                        } catch(NumberFormatException e) {
                            validationStatus = MemberIdValidationStatus.InvalidId;
                        }

                        switch(validationStatus) {
                            case InvalidId:
                                this.errorDisplay.setText("Invalid Number");
                                this.errorDisplay.setForeground(new Color(255, 0, 0));
                                this.errorDisplay.setVisible(true);

                                GuiTerminal.this.frame.revalidate();
                                GuiTerminal.this.frame.repaint();
                                return;
                            case Suspended:
                                this.errorDisplay.setText("Suspended");
                                this.errorDisplay.setForeground(new Color(255, 0, 0));
                                this.errorDisplay.setVisible(true);

                                GuiTerminal.this.frame.revalidate();
                                GuiTerminal.this.frame.repaint();
                                return;
                            case Valid:
                                memberIdBox.setEditable(false);
        
                                this.memberIdValidationStatusDisplay.setText("Member Number Validated");
                                this.memberIdValidationStatusDisplay.setForeground(new Color(0, 0, 0));
                                this.memberIdValidationStatusDisplay.setVisible(true);
                                
                                this.dateBox.setVisible(true);

                                moveBelow(this.self, this.dateBox, 10);

                                GuiTerminal.this.frame.revalidate();
                                GuiTerminal.this.frame.repaint();

                                this.status = BillStatus.InputDate;

                                return;
                            default:
                                throw new IllegalStateException();
                        }
                    case InputDate:
                        try {
                            this.month = Integer.parseInt(this.dateBox.getText().substring(0, 2));
                            if(this.dateBox.getText().charAt(2) != '-') {
                                throw new NumberFormatException("Invalid date format-1");
                            }
                            this.day = Integer.parseInt(this.dateBox.getText().substring(3, 5));
                            if(this.dateBox.getText().charAt(5) != '-') {
                                throw new NumberFormatException("Invalid date format-2");
                            }
                            this.year = Integer.parseInt(this.dateBox.getText().substring(7));
                            if(this.dateBox.getText().length() != 10) {
                                throw new StringIndexOutOfBoundsException();
                            }

                            LocalDate.of(this.year, this.month, this.day);

                            GuiTerminal.this.moveBelow(this.self, this.serviceCodeBox, 10);

                            this.serviceCodeBox.setVisible(true);

                            this.dateBox.setEditable(false);
                            this.errorDisplay.setVisible(false);
                            
                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            this.status = BillStatus.InputServiceCode;
                            
                            return;
                        } catch(NumberFormatException | StringIndexOutOfBoundsException e) {
                            this.errorDisplay.setText("Date must be in MM-DD-YYYY format");
                            this.errorDisplay.setForeground(new Color(255, 0, 0));
                            this.errorDisplay.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        } catch(DateTimeException e) {
                            this.errorDisplay.setText("Invalid Date");
                            this.errorDisplay.setForeground(new Color(255, 0, 0));
                            this.errorDisplay.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        }
                    case InputServiceCode:
                        try {
                            this.serviceCode = Integer.parseInt(this.serviceCodeBox.getText());
                            String serviceName = GuiTerminal.this.chocAn.lookupServiceCode(this.serviceCode).serviceName;

                            this.serviceCodeBox.setEditable(false);

                            this.errorDisplay.setText("Verify that \"" + serviceName + "\" was the provided service");
                            this.errorDisplay.setForeground(new Color(0, 0, 0));
                            this.errorDisplay.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();

                            this.status = BillStatus.VerifyServiceCode;
                            return;
                        } catch(NumberFormatException e) {
                            this.errorDisplay.setText("Service code must be in decimal integer form");
                            this.errorDisplay.setForeground(new Color(255, 0, 0));
                            this.errorDisplay.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        } catch(InvalidServiceCodeException e) {
                            
                            this.errorDisplay.setText("Invalid Service Code");
                            this.errorDisplay.setForeground(new Color(255, 0, 0));
                            this.errorDisplay.setVisible(true);

                            GuiTerminal.this.frame.revalidate();
                            GuiTerminal.this.frame.repaint();
                            return;
                        }
                    case VerifyServiceCode:
                        this.errorDisplay.setVisible(false);
                        
                        this.commentBox.setVisible(true);

                        GuiTerminal.this.moveBelow(this.self, this.commentBox, 10);

                        GuiTerminal.this.frame.revalidate();
                        GuiTerminal.this.frame.repaint();

                        this.status = BillStatus.InputComments;
                        return; 
                    case InputComments:
                        GuiTerminal.this.chocAn.writeServiceRecord(this.dateBox.getText(), providerId, this.memberId, this.serviceCode, this.commentBox.getText());

                        state = GUIState.ProviderMain;
                        transitioned = true;
                        return;
                    default:
                        break;
                }
            }
        });
        
        this.workPane.add(submitButton);
        this.setX(submitButton, 150);
        this.moveBelow(submitButton, memberIdBox, 10);

        JLabel memberIdValidationStatusDisplay = this.createLabel("MemberIdValidationStatusDisplay", memberIdBox, 10);
        memberIdValidationStatusDisplay.setVisible(false);

        JTextField dateBox = this.createTextField("Date Provided", "DateBox", memberIdValidationStatusDisplay, 10);
        dateBox.setVisible(false);
        JTextField serviceCodeBox = this.createTextField("Service Code", "ServiceCodeBox", dateBox, 10);
        serviceCodeBox.setVisible(false);
        JTextField commentBox = this.createTextField("Comments", "CommentBox", serviceCodeBox, 10);
        commentBox.setVisible(false);

        JLabel errorDisplay = this.createLabel("ErrorDisplay", null, 0);
        errorDisplay.setVisible(false);

        frame.revalidate();
        frame.repaint();
    }

    private void setupProviderViewReport() {
        this.workPane.removeAll();
        this.backState = GUIState.ProviderMain;
        this.backButton.setText("Back");
        JPanel viewportPanel = new JPanel(new SpringLayout());
        viewportPanel.setPreferredSize(new Dimension(400, 600));
        viewportPanel.setAutoscrolls(true);
        JScrollPane scrollPane = new JScrollPane(viewportPanel);
        scrollPane.setName("ScrollPane");
        scrollPane.setPreferredSize(new Dimension(400, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        this.workPane.add(scrollPane);
        try {
            ProviderReport report = this.chocAn.runProviderReport(this.providerId);
            GuiTerminal.formatProviderReport(viewportPanel, report);
        } catch(InvalidProviderNumberException e) {
            throw new RuntimeException();
        }
        this.frame.revalidate();
        this.frame.repaint();
    }

    private void setupRunMainAccountingProcedure() {
        this.workPane.removeAll();

        this.backState = GUIState.LoginSelection;
        this.backButton.setText("Back");

        JPanel viewportPanel = new JPanel(new SpringLayout());
        viewportPanel.setPreferredSize(new Dimension(400, 600));
        viewportPanel.setAutoscrolls(true);

        JScrollPane scrollPane = new JScrollPane(viewportPanel);
        scrollPane.setName("ScrollPane");
        scrollPane.setPreferredSize(new Dimension(400, GuiTerminal.WINDOW_HEIGHT - GuiTerminal.BACK_PANE_HEIGHT));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        this.workPane.add(scrollPane);

        JButton nextButton = new JButton("Next");
        nextButton.setName("Next");

        Dimension nextButtonSize = new Dimension(75, 25);
        nextButton.setMinimumSize(nextButtonSize);
        nextButton.setPreferredSize(nextButtonSize);
        nextButton.setMaximumSize(nextButtonSize);

        nextButton.addActionListener(new ActionListener() {
            private JPanel inner = viewportPanel;
            private boolean formattedSummary = false; 

            private AccountingProcedureReport report = null;

            {
                report = GuiTerminal.this.chocAn.runMainAccountingProcedure();
                this.setupPage();
            }

            @Override
            public void actionPerformed(ActionEvent arg0) {
                this.setupPage();
                if(GuiTerminal.this.state != GUIState.RunMainAccountingProcedure) {
                    GuiTerminal.this.backPane.remove(nextButton);
                }
            }

            private void setupPage() {
                viewportPanel.removeAll();
                if(this.report.memberReports.size() != 0) {
                    MemberReport report = this.report.memberReports.remove(this.report.memberReports.size() - 1);
                    GuiTerminal.formatMemberReport(viewportPanel, report);
                    return;
                } else if(this.report.providerReports.size() != 0) {
                    ProviderReport report = this.report.providerReports.remove(this.report.providerReports.size() - 1);
                    GuiTerminal.formatProviderReport(viewportPanel, report);
                    return;
                } else if(!this.formattedSummary) {
                    SummaryReport report = this.report.summaryReport;
                    GuiTerminal.formatSummaryReport(this.inner, report);
                    this.formattedSummary = true;
                    return;
                } else {
                    GuiTerminal.this.state = GUIState.LoginSelection;
                    GuiTerminal.this.transitioned = true;
                    return;
                }
            }
        });
        GuiTerminal.this.backPane.add(nextButton);
        GuiTerminal.setX(GuiTerminal.this.backPane, nextButton, 325);
        GuiTerminal.moveBelow(GuiTerminal.this.backPane, nextButton, null, 0);

        this.frame.revalidate();
        this.frame.repaint();
    }

    private JLabel createLabel(
        String name,
        JComponent target,
        int amountBelow
    ) {
        JLabel newLabel = new JLabel();
        newLabel.setName(name);
        newLabel.setHorizontalAlignment(SwingConstants.CENTER);
        newLabel.setVerticalAlignment(SwingConstants.TOP);

        Dimension labelSize = new Dimension(400, 25);
        newLabel.setMinimumSize(labelSize);
        newLabel.setPreferredSize(labelSize);
        newLabel.setMaximumSize(labelSize);

        this.workPane.add(newLabel);
        this.setX(newLabel, 0);
        this.moveBelow(newLabel, target, amountBelow);

        return newLabel;
    }

    private static JLabel createLabel(
        Container container,
        String name,
        JComponent target,
        int amountBelow
    ) {
        JLabel newLabel = new JLabel();
        newLabel.setName(name);
        newLabel.setHorizontalAlignment(SwingConstants.CENTER);
        newLabel.setVerticalAlignment(SwingConstants.TOP);

        Dimension labelSize = new Dimension(400, 25);
        newLabel.setMinimumSize(labelSize);
        newLabel.setPreferredSize(labelSize);
        newLabel.setMaximumSize(labelSize);

        container.add(newLabel);
        GuiTerminal.setX(container, newLabel, 0);
        GuiTerminal.moveBelow(container, newLabel, target, amountBelow);

        return newLabel;
    }

    private class EntryFocusListener implements FocusListener {
        private JTextField self;
        private String filler = null;
        private boolean userData = false;

        EntryFocusListener(JTextField field, String filler) {
            this.self = field;
            this.filler = filler;
        }

        @Override
        public void focusGained(FocusEvent e) {
            if(!this.userData && self.getText().equals(this.filler)) {
                this.userData = true;
                self.setText("");
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if(self.getText().equals("")) {
                this.userData = false;
                self.setText(this.filler);
            }
        }

        static EntryFocusListener findEntryFocusListener(FocusListener[] listeners) {
            for(FocusListener listener: listeners) {
                if(listener instanceof EntryFocusListener) {
                    return (EntryFocusListener) listener;
                }
            }
            return null;
        } 
    } 

    private JTextField createTextField(
        String whenEmptyNotFocused, 
        String name,
        JComponent target,
        int amountBelow
    ) {
        JTextField newTextField = new JTextField();
        newTextField.setName(name);
        newTextField.setText(whenEmptyNotFocused);

        Dimension textFieldSize = new Dimension(200, 25);
        newTextField.setMinimumSize(textFieldSize);
        newTextField.setPreferredSize(textFieldSize);
        newTextField.setMaximumSize(textFieldSize);

        newTextField.addFocusListener(new EntryFocusListener(newTextField, whenEmptyNotFocused));

        this.workPane.add(newTextField);
        this.setX(newTextField, 100);
        this.moveBelow(newTextField, target, amountBelow);

        return newTextField;
    }

    private JButton createMoveButton(String title, GUIState targetState, Component target, int amount) {
        JButton newButton = new JButton(title);

        Dimension buttonSize = new Dimension(GuiTerminal.WINDOW_WIDTH / 2, 50);
        newButton.setMinimumSize(buttonSize);
        newButton.setPreferredSize(buttonSize);
        newButton.setMaximumSize(buttonSize);
        
        newButton.addActionListener(new ActionListener() {
            private GUIState target = targetState;

			@Override
			public void actionPerformed(ActionEvent buttonPressed) {
                GuiTerminal.this.state = this.target;
                GuiTerminal.this.transitioned = true;
			}
        });

        this.workPane.add(newButton);
        this.setX(newButton, 100);
        this.moveBelow(newButton, target, amount);
        
        return newButton;
    }

    private void moveBelow(Component self, Component target, int amount) {
        GuiTerminal.moveBelow(this.workPane, self, target, amount);
    }

    private static void moveBelow(Container container, Component self, Component target, int amount) {
        SpringLayout layout = (SpringLayout) container.getLayout();
        if(target != null) {
            layout.getConstraints(self).setY(Spring.sum(layout.getConstraints(target).getConstraint(SpringLayout.SOUTH), Spring.constant(amount)));
        } else {
            layout.getConstraints(self).setY(Spring.constant(amount));
        }
    }

    private void setX(Component component, int x) {
        GuiTerminal.setX(this.workPane, component, x);
    }

    private static void setX(Container container, Component component, int x) {
        ((SpringLayout) container.getLayout()).getConstraints(component).setX(Spring.constant(x));
    }
}