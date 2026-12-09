package UnsafeControlActions;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Map;
import java.util.Vector;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;

import DataType.AnalysisData;
import DataType.CAData;
import DataType.StateData;
import DataType.StateData.Transition;
import DataType.SystemModelData;

import Utility.TMGridBagConstraints;
import Utility.TMGridBagLayout;

// 森元が追加
// 時間制約などの条件を入力するためのクラス
public class StateMachineWithCondition extends JFrame implements ActionListener{
	
	private AnalysisData analysisData = AnalysisData.getInstance();
	private DefaultListModel<StateData> stateData = analysisData.getStateData();
	private SystemModelData systemModelData = analysisData.getSystemModelData();
	private Map<String, DefaultListModel<StateData>> CSMapList = systemModelData.getCSMapList();
	private Map<String, DefaultListModel<CAData>> CAMapList = systemModelData.getCAMapList();
	private JComboBox combo;
	private String modelName;
	private int comboNum = 0;
	private JComboBox stateCombo;
	private JTextField invariantField = new JTextField(10);
	private JTextField guardField = new JTextField(10);
	private JTextField syncField = new JTextField(10);
	private JTextField updateField = new JTextField(10);


	private JList invariantList;
	private StateData nowState;
	
	private JPanel panel = new JPanel();
	Container contentPane;
	private JComboBox transitionCombo;
	
	public StateMachineWithCondition(){
		displayCondition();
	}
	
	// TMGridBagConstraintメモ
	// よこ、たて、はば、高さ
	public void displayCondition() {
		/*
		//frame = new JFrame("Input Condition");
		JFrame frame = new JFrame("Input Condition");	//e.getComponent().getName()だと、nullになってしまう。後で修正必要
		frame.setSize(600, 400);
		//frame.setLocation( , ) ダブルクリック時点の場所に設置したい
		frame.setVisible(true);
		*/
		setTitle("Input Condition");
		setBounds(100, 100, 600, 400);
		setVisible(true);
		// 遷移コンボボックスを再生成するために、panelをglobalにする必要がある
		//JPanel panel = new JPanel();
		
		//*****************ここからInvariant*************//
		JLabel invariantLabel = new JLabel("Invariant");
		JButton invariantButton = new JButton("Add");
		Vector<String> nowStateInvariants = new Vector<String>();
		
		TMGridBagLayout layout = new TMGridBagLayout(5, 7, 3, -1);
		//panel.setLayout(layout);
		setLayout(layout);

		//状態コンボボックスを表示し、選択された値のリストを表示する
		combo = systemModelData.getCombo();
		modelName = (String)combo.getSelectedItem();	//コンボボックスで選択中の名前を取得
		systemModelData.genStateComboBox(modelName);
		stateCombo = systemModelData.getStateCombo();
		
		nowState = searchCurrentState(); // 現在の状態をDefaultListModelから探す
		// 現在の状態が持つ時間制約のリストを得る
		if(nowState.getInvariants() != null) {
			for(int i = 0; i < nowState.getInvariants().size(); i++) {
				nowStateInvariants.add(nowState.getInvariants().get(i));
			}
			invariantList = new JList(nowStateInvariants);
			// 後で追加
			//panel.add(invariantList);

		}
		

		JLabel stateLabel = new JLabel("Please select state:");
		stateLabel.setBounds(0, (int)analysisData.getWindowSize().getHeight()-250, 200, 40);
		//panel.add(stateLabel, new TMGridBagConstraints(0, 0, 1, 1));
		add(stateLabel, new TMGridBagConstraints(0, 0, 1, 1));
		stateCombo.setBounds(0, (int)analysisData.getWindowSize().getHeight()-200, 200, 40);
		stateCombo.addActionListener(this);
		stateCombo.setActionCommand("stateCombo");	//アクションコマンドへの追加は、setSelectedIndexのあとじゃないと、動作してしまう
		//panel.add(stateCombo, new TMGridBagConstraints(1, 0, 1, 1));
		add(stateCombo, new TMGridBagConstraints(1, 0, 1, 1));
		
		invariantButton.addActionListener(this);
		invariantButton.setActionCommand("invariantAdd");

		// パネルに追加
		//panel.add(invariantLabel, new TMGridBagConstraints(2, 0, 1, 1));
		//panel.add(invariantField, new TMGridBagConstraints(3, 0, 1, 1));
		//panel.add(invariantButton, new TMGridBagConstraints(4, 0, 1, 1));
		add(invariantLabel, new TMGridBagConstraints(2, 0, 1, 1));
		add(invariantField, new TMGridBagConstraints(3, 0, 1, 1));
		add(invariantButton, new TMGridBagConstraints(4, 0, 1, 1));

		
		// 状態遷移用のコンボボックスを生成
		stateData = systemModelData.getCSMapList().get(modelName);			// コンボボックスで選択中の名前のstateDataを得る
		stateData.get(stateCombo.getSelectedIndex()).getTransitions();	// 状態コンボボックスで選択中の状態の遷移リストを得る
		// 遷移リストから遷移コンボボックスを生成
		String stateName = (String)stateCombo.getSelectedItem();
		systemModelData.genTransitionComboBox(modelName, stateName);			// 遷移コンボボックスを生成
		transitionCombo = systemModelData.getTransitionCombo();			// 遷移コンボボックスを取得
		JLabel transitionLabel = new JLabel("Please select transition destination");
		transitionLabel.setBounds(200, (int)analysisData.getWindowSize().getHeight()-250, 200, 40);
		//panel.add(transitionLabel, new TMGridBagConstraints(0, 2, 1, 1));
		add(transitionLabel, new TMGridBagConstraints(0, 2, 1, 1));
		transitionCombo.setBounds(200, (int)analysisData.getWindowSize().getHeight()-200, 200, 40);
		transitionCombo.addActionListener(this);
		transitionCombo.setActionCommand("transitionCombo");
		//panel.add(transitionCombo, new TMGridBagConstraints(1, 2, 1, 1));
		add(transitionCombo, new TMGridBagConstraints(1, 2, 1, 1));
		
		//***********************ここからGuard************************
		JLabel guardLabel = new JLabel("Guard");
		JButton guardButton = new JButton("Add");
		Vector<String> nowStateGuards = new Vector<String>();	
		
		guardButton.addActionListener(this);
		guardButton.setActionCommand("guardAdd");
		
		// パネルに追加
		//panel.add(guardLabel, new TMGridBagConstraints(2, 2, 1, 1));
		//panel.add(guardField, new TMGridBagConstraints(3, 2, 1, 1));
		//panel.add(guardButton, new TMGridBagConstraints(4, 2, 1, 1));
		add(guardLabel, new TMGridBagConstraints(2, 2, 1, 1));
		add(guardField, new TMGridBagConstraints(3, 2, 1, 1));
		add(guardButton, new TMGridBagConstraints(4, 2, 1, 1));
		
		//***********************ここからSync************************
		JLabel syncLabel = new JLabel("Sync");
		JButton syncButton = new JButton("Add");
		Vector<String> nowStateSync = new Vector<String>();	
		
		syncButton.addActionListener(this);
		syncButton.setActionCommand("syncAdd");
		
		// パネルに追加
		//panel.add(guardLabel, new TMGridBagConstraints(2, 2, 1, 1));
		//panel.add(guardField, new TMGridBagConstraints(3, 2, 1, 1));
		//panel.add(guardButton, new TMGridBagConstraints(4, 2, 1, 1));
		add(syncLabel, new TMGridBagConstraints(2, 4, 1, 1));
		add(syncField, new TMGridBagConstraints(3, 4, 1, 1));
		add(syncButton, new TMGridBagConstraints(4, 4, 1, 1));
		
		//***********************ここからSync************************
		JLabel updateLabel = new JLabel("Update");
		JButton updateButton = new JButton("Add");
		Vector<String> nowStateUpdate = new Vector<String>();	

		updateButton.addActionListener(this);
		updateButton.setActionCommand("updateAdd");

		// パネルに追加
		//panel.add(guardLabel, new TMGridBagConstraints(2, 2, 1, 1));
		//panel.add(guardField, new TMGridBagConstraints(3, 2, 1, 1));
		//panel.add(guardButton, new TMGridBagConstraints(4, 2, 1, 1));
		add(updateLabel, new TMGridBagConstraints(2, 6, 1, 1));
		add(updateField, new TMGridBagConstraints(3, 6, 1, 1));
		add(updateButton, new TMGridBagConstraints(4, 6, 1, 1));
	}
	
	// 状態リストから、現在のコンボボックスの名前と同じ状態を得る
	public StateData searchCurrentState() {
		StateData nowState = null;
		for(int i = 0; i < stateData.size(); i++) {
			if(stateData.get(i).getTitle().equals((String)stateCombo.getSelectedItem())) {
				nowState = stateData.get(i);
				break;
			}
		}
		return nowState;
	}

	@Override
	public void actionPerformed(ActionEvent arg0) {
		// TODO Auto-generated method stub
		// Addボタンが押された時の処理
		String actionCommand = arg0.getActionCommand();
		if (actionCommand.equals("invariantAdd")) {
			String text = invariantField.getText();
			nowState.addInvariant(text);
			
			invariantField.setText("");
			
			// Addボタンが押されたら、メインフレームも更新したいけど以下の文じゃできない
			//this.repaint();
			
		}
		else if (actionCommand.equals("guardAdd")) {
			String text = guardField.getText();
			String destination = (String) transitionCombo.getSelectedItem();// 遷移コンボボックスの名前を取得
			// 現在の状態の遷移リストを取得し、遷移コンボボックスの名前と一致する遷移を探す
			for(int i = 0; i < nowState.getTransitions().size(); i++) {
				Transition transition = nowState.getTransitions().get(i);
				int id = transition.getNextState();	//遷移先の状態の番号を得る
				StateData nextStateData = CSMapList.get(modelName).get(id);	// 遷移先の状態を得る
				// 遷移先の状態と遷移コンボボックスの名前が一致したら、transitionの
				if(nextStateData.getTitle().equals(destination)) {
					transition.addGuard(text);
					//nowState.getTransitions().get(i).setGuard(text); こっちじゃないとダメかも？
					break;
				}
			}
			
			guardField.setText("");
			
			// Addボタンが押されたら、メインフレームも更新したいけど以下の文じゃできない
			//this.repaint();
		}
		else if (actionCommand.equals("syncAdd")) {
			String text = syncField.getText();
			String destination = (String) transitionCombo.getSelectedItem();// 遷移コンボボックスの名前を取得
			// 現在の状態の遷移リストを取得し、遷移コンボボックスの名前と一致する遷移を探す
			for(int i = 0; i < nowState.getTransitions().size(); i++) {
				Transition transition = nowState.getTransitions().get(i);
				int id = transition.getNextState();	//遷移先の状態の番号を得る
				StateData nextStateData = CSMapList.get(modelName).get(id);	// 遷移先の状態を得る
				// 遷移先の状態と遷移コンボボックスの名前が一致したら、transitionの
				if(nextStateData.getTitle().equals(destination)) {
					transition.addSync(text);
					//nowState.getTransitions().get(i).setGuard(text); こっちじゃないとダメかも？
					break;
				}
			}
			
			syncField.setText("");
			
			// Addボタンが押されたら、メインフレームも更新したいけど以下の文じゃできない
			//this.repaint();
		}
		else if (actionCommand.equals("updateAdd")) {
			String text = updateField.getText();
			String destination = (String) transitionCombo.getSelectedItem();// 遷移コンボボックスの名前を取得
			// 現在の状態の遷移リストを取得し、遷移コンボボックスの名前と一致する遷移を探す
			for(int i = 0; i < nowState.getTransitions().size(); i++) {
				Transition transition = nowState.getTransitions().get(i);
				int id = transition.getNextState();	//遷移先の状態の番号を得る
				StateData nextStateData = CSMapList.get(modelName).get(id);	// 遷移先の状態を得る
				// 遷移先の状態と遷移コンボボックスの名前が一致したら、transitionの
				if(nextStateData.getTitle().equals(destination)) {
					transition.addUpdate(text);
					//nowState.getTransitions().get(i).setGuard(text); こっちじゃないとダメかも？
					break;
				}
			}
			
			updateField.setText("");
			
			// Addボタンが押されたら、メインフレームも更新したいけど以下の文じゃできない
			//this.repaint();
		}
		// 状態コンボボックスが選択された時の処理
		else if(actionCommand.equals("stateCombo")) {		
			String stateName = (String)stateCombo.getSelectedItem();	// コンボボックスで選択中の名前を取得
			nowState = searchCurrentState();
			//systemModelData.genTransitionComboBox(modelName, stateName);// 選択された状態名から、遷移ボックスを再生成
			//transitionCombo = systemModelData.getTransitionCombo();

			remove(transitionCombo);
			//repaint();
			//displayCondition();
			systemModelData.genTransitionComboBox(modelName, stateName);// 選択された状態名から、遷移ボックスを再生成
			transitionCombo = systemModelData.getTransitionCombo();
			transitionCombo.setBounds(200, (int)analysisData.getWindowSize().getHeight()-200, 200, 40);
			transitionCombo.addActionListener(this);
			transitionCombo.setActionCommand("transitionCombo");
			add(transitionCombo, new TMGridBagConstraints(1, 2, 1, 1));
			
			//repaint();
			this.revalidate();
			
			//System.out.println(transitionCombo.getItemAt(0));
		}
		else if(actionCommand.equals("transitionCombo")) {
			
		}
		
		//repaint();
		
		//displayCondition();
	}

}
