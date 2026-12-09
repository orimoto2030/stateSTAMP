package UnsafeControlActions;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import DataType.AnalysisData;
import DataType.DeclarationData;
import DataType.SystemModelData;
import Utility.TMGridBagConstraints;
import Utility.TMGridBagLayout;

//森元が追加
//チャネルやクロック、変数などの宣言を入力するためのクラス
public class StateMachineWithDeclaration implements ActionListener{
	
	private JTextField globalTypeField = new JTextField(10);
	private JTextField globalValueField = new JTextField(10);
	private JTextField localTypeField = new JTextField(10);
	private JTextField localValueField = new JTextField(10);
	private AnalysisData analysisData = AnalysisData.getInstance();
	private SystemModelData systemModelData = analysisData.getSystemModelData();
	private JComboBox systemModelCombo;
	private JScrollPane globalSp = new JScrollPane();
	private JScrollPane localSp = new JScrollPane();
	private DefaultListModel<DeclarationData> globalListModel = analysisData.getDeclarationData();
	//private Map<String, Set<String>> globalListModel2 = analysisData.getDeclarationData2();
	private DefaultListModel<DeclarationData> localListModel;
	private DeclarationData declarationData;
	private JList globalList, localList;
	
	
	// localListModelはnullだからダメと言われる、ConstrolStatesクラスなどのときには、mapListを用いると解決できていた、何故かは不明
	// ControlStructureクラスで、最初に空のものをnewしていた
	// 後で要修正
	//private Map<String, DefaultListModel<DeclarationData>> testModel;
	private Map<String, Set<String>> testList;
	
	public StateMachineWithDeclaration() {
		display();
	}
	
	private void display() {
		
		JFrame frame = new JFrame("Input Declaration");
		frame.setBounds(100, 100, 600, 400);
		frame.setVisible(true);
		
		//グローバル宣言用ラベル及びボタン
		JLabel globalLabel = new JLabel("Global");
		JLabel globalTypeLabel = new JLabel("Type:");
		JLabel globalValueLabel = new JLabel("Value:");
		JButton globalAddButton = new JButton("Add");
		JButton globalDeleteButton = new JButton("Delete");
		globalList = new JList(globalListModel);
		globalSp.getViewport().setView(globalList);
		
		//globalListModelを追加すると、DataType.DeclarationData@...という風に表示されてしまう
		//globalListModelからDeclarationDataを取り出し、keyとvalueをくっつけてStringで表示してみる
		//declarationData 
		//Map<String, Set<String>>を表示しみる
		//testList = analysisData.getDeclarationData2();
		//globalList = new JList(testList);
		
		
		
		globalAddButton.addActionListener(this);
		globalAddButton.setActionCommand("globalAdd");
		globalDeleteButton.addActionListener(this);
		globalDeleteButton.setActionCommand("globalDelete");
		
		//ローカル宣言用ラベル、ボタン及びコンボボックス
		JLabel localLabel = new JLabel("Local");
		JLabel localTypeLabel = new JLabel("Type:");
		JLabel localValueLabel = new JLabel("Value");
		JButton localAddButton = new JButton("Add");
		JButton localDeleteButton = new JButton("Delete");
		systemModelCombo = systemModelData.getCombo();
		String modelName = (String)systemModelCombo.getSelectedItem();
		localListModel = systemModelData.getDeclarationMapList().get(modelName);
		//test
		Map<String, DefaultListModel<DeclarationData>> dDataMap = systemModelData.getDeclarationMapList();
		DefaultListModel<DeclarationData> dData = dDataMap.get(modelName);
		
		localList = new JList(localListModel);
		localSp.getViewport().setView(localList);
	
		localAddButton.addActionListener(this);
		localAddButton.setActionCommand("localAdd");
		localDeleteButton.addActionListener(this);
		localDeleteButton.setActionCommand("localDelete");
		systemModelCombo.addActionListener(this);
		systemModelCombo.setActionCommand("systemModelCombo");
		
		TMGridBagLayout layout = new TMGridBagLayout(2, 12, 1, -1);
		frame.setLayout(layout);
		
		frame.add(globalLabel, new TMGridBagConstraints(0, 0, 1, 1));
		frame.add(globalTypeLabel, new TMGridBagConstraints(0, 1, 1, 1));
		frame.add(globalTypeField, new TMGridBagConstraints(1, 1, 1, 1));
		frame.add(globalValueLabel, new TMGridBagConstraints(0, 2, 1, 1));
		frame.add(globalValueField, new TMGridBagConstraints(1, 2, 1, 1));
		frame.add(globalAddButton, new TMGridBagConstraints(1, 3, 1, 1));
		frame.add(globalSp, new TMGridBagConstraints(1, 4, 1, 1));
		frame.add(globalDeleteButton, new TMGridBagConstraints(1, 5, 1, 1));
		
		
		frame.add(localLabel, new TMGridBagConstraints(0, 6, 1, 1));
		frame.add(systemModelCombo, new TMGridBagConstraints(1, 6, 1, 1));
		frame.add(localTypeLabel, new TMGridBagConstraints(0, 7, 1, 1));
		frame.add(localTypeField, new TMGridBagConstraints(1, 7, 1, 1));
		frame.add(localValueLabel, new TMGridBagConstraints(0, 8, 1, 1));
		frame.add(localValueField, new TMGridBagConstraints(1, 8, 1, 1));
		frame.add(localAddButton, new TMGridBagConstraints(1, 9, 1, 1));
		frame.add(localSp, new TMGridBagConstraints(1, 10, 1, 1));
		frame.add(localDeleteButton, new TMGridBagConstraints(1, 11, 1, 1));
	}
	

	@Override
	public void actionPerformed(ActionEvent arg0) {
		// TODO Auto-generated method stub
		// globalAddボタンが押された時の処理
		String actionCommand = arg0.getActionCommand();
		if(actionCommand.equals("globalAdd")){
			if(globalTypeField.getText() != null && globalValueField.getText() != null) {
				String typeText = globalTypeField.getText();
				String valueText = globalValueField.getText();
	
				// 既に同じtypeがあるか調べる
				int flag = 0;
				for(int i = 0; i < globalListModel.size(); i++) {
					// 既に同じtypeがあるなら、そのリストのvaluesに追加
					if(globalListModel.get(i).getType().equals(typeText)) {
						globalListModel.get(i).addValueList(valueText);
						flag = 1;
						break;
					}
				}
				// 同じtypeがなかったら、新たに追加
				if(flag == 0) {
					declarationData = new DeclarationData();
					declarationData.setType(typeText);
					declarationData.addValueList(valueText);
					globalListModel.addElement(declarationData);
				}
				
				globalTypeField.setText("");
				globalValueField.setText("");
			}
		}
		else if(actionCommand.equals("localAdd")) {
			if(localTypeField.getText() != null && localValueField.getText() != null) {
				String typeText = localTypeField.getText();
				String valueText = localValueField.getText();
				
				String systemModelName = (String)systemModelCombo.getSelectedItem();
				localListModel = systemModelData.getDeclarationMapList().get(systemModelName);
				
				// 既に同じtypeがあるか調べる
				int flag = 0;
				for(int i = 0; i < localListModel.size(); i++) {
					// 既に同じtypeがあるなら、そのリストのvaluesに追加
					if(localListModel.get(i).getType().equals(typeText)) {
						localListModel.get(i).addValueList(valueText);
						flag = 1;
						break;
					}
				}
				// 同じtypeがなかったら、新たに追加
				if(flag == 0) {
					declarationData = new DeclarationData();
					declarationData.setType(typeText);
					declarationData.addValueList(valueText);
					localListModel.addElement(declarationData);
				}
				
				localTypeField.setText("");
				localValueField.setText("");
			}
		}
		else if(actionCommand.equals("globalDelete")) {
			if(globalList.getSelectedIndex() >= 0) {
				globalListModel.remove(globalList.getSelectedIndex());
			}
			
		}
		else if(actionCommand.equals("localDelete")) {
			if(localList.getSelectedIndex() >= 0) {
				localListModel.remove(localList.getSelectedIndex());
			}
			
		}
		else if(actionCommand.equals("systemModelCombo")) {
			String name = (String)systemModelCombo.getSelectedItem();
			localListModel = systemModelData.getDeclarationMapList().get(name);
			localList = new JList(localListModel);
			localSp.getViewport().setView(localList);
			
		}
		
	}

}
