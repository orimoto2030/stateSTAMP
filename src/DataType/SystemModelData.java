package DataType;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Vector;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

import DataType.StateData.Transition;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

//森元が新規に追加
public class SystemModelData extends JPanel implements ActionListener{
	private DefaultListModel<CAData> controlActions = new DefaultListModel<CAData>();
	private DefaultListModel<StateData> controlStates = new DefaultListModel<StateData>();
	private String name;
	private ArrayList<ModelComponent> listModel;
	private JComboBox combo;
	private JComboBox stateCombo;
	private JComboBox transitionCombo;
	private ArrayList<Transition> transitions;
	
	//各コンポーネント名をキーとするCA及びCSのリスト
	private Map<String, DefaultListModel<CAData>> CAMapList = new HashMap<>();
	private Map<String, DefaultListModel<StateData>> CSMapList = new HashMap<>();
	
	//各コンポーネント名をキーとするDeclarationのリスト
	private Map<String, DefaultListModel<DeclarationData>> DeclarationMapList = new HashMap<>();
	
	AnalysisData analysisData = AnalysisData.getInstance();
	
	public SystemModelData(){
	}
	
	// システムモデルのコンボボックスを生成
	public void genComboBox()
	{		
		listModel = AnalysisData.getInstance().getModelComponentData();
		
		Vector<String> combodata = new Vector<String>();
		
		for(int i = 0; i < listModel.size(); i++) {
			combodata.add(listModel.get(i).getName());
		}
		//JComboBox 
		combo = new JComboBox(combodata);
	}
	
	// 状態コンボボックスを生成
	public void genStateComboBox(String name)
	{
		Vector<String> combodata = new Vector<String>();
		for(int i = 0; i < CSMapList.get(name).size(); i++) {
			combodata.add(CSMapList.get(name).get(i).getTitle());
		}
		//JComboBox
		stateCombo = new JComboBox(combodata);
	}
	
	// 遷移コンボボックスを生成
	public void genTransitionComboBox(String modelName, String stateName) {
		Vector<String> combodata = new Vector<String>();
		for(int i = 0; i < CSMapList.get(modelName).size(); i++) {
			// CSListの各状態のタイトルとstateNameを比較して、選択中の状態を得る
			if(CSMapList.get(modelName).get(i).getTitle().equals(stateName)) {
				StateData sdata = CSMapList.get(modelName).get(i);
				// 選択中の状態のtransitionsを得て、combodataに追加
				for(int j = 0; j < sdata.getTransitions().size(); j++) {
					// 遷移先の状態を番号で管理しているので、その番号の状態のtitleを得る
					int id = sdata.getTransitions().get(j).getNextState();		// 遷移先の状態の番号を得る
					StateData nextStateData = CSMapList.get(modelName).get(id);	// 遷移先の状態を得る
					combodata.add(nextStateData.getTitle());						// 遷移先の状態のtitleを、combodataに追加
				}
				break;
			}
		}
		
		transitionCombo = new JComboBox(combodata);
	}
	
	public JComboBox getCombo() {
		return combo;
	}
	
	public JComboBox getStateCombo() {
		return stateCombo;
	}
	
	public JComboBox getTransitionCombo() {
		return transitionCombo;
	}
	
	public DefaultListModel<CAData> getCA(){
		return controlActions;
	}
	
	public DefaultListModel<StateData> getCS(){
		return controlStates;
	}
	
	public Map<String, DefaultListModel<CAData>> getCAMapList(){
		return CAMapList;
	}
	
	public Map<String, DefaultListModel<StateData>> getCSMapList(){
		return CSMapList;
	}
	
	public void setCAMapList(String name, DefaultListModel<CAData> ca) {
		CAMapList.put(name, ca);
	}
	
	public void setCSMapList(String name, DefaultListModel<StateData> sd) {
		CSMapList.put(name, sd);
	}
	
	public Map<String, DefaultListModel<DeclarationData>> getDeclarationMapList(){
		return DeclarationMapList;
	}
	
	public void setDeclarationsList(String name, DefaultListModel<DeclarationData> declarations) {
		DeclarationMapList.put(name, declarations);
	}
	
	public void actionPerformed(ActionEvent e) {
	}
}
