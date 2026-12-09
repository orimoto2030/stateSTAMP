package UnsafeControlActions;

import Utility.TMGridBagConstraints;
import Utility.TMGridBagLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.Objects;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import DataType.AnalysisData;
import DataType.CAData;
import DataType.StateData;
//森元が追加
import DataType.SystemModelData;

public class ControlActions extends JPanel implements ActionListener {
	JTextField titleField, noteField;
	JLabel exp;
	JList list;
	

	AnalysisData analysisData = AnalysisData.getInstance();
	DefaultListModel<CAData> listModel;
	CAData myData;
	
	//森元が追加
	private SystemModelData systemModelData = analysisData.getSystemModelData();
	//private SystemModelData systemModelData = new SystemModelData();
	//private SystemModelData systemModelData = analysisData.getSystemModelData();
	//private Map<String, DefaultListModel<CAData>> CAMapList = systemModelData.getCAMapList();
	private Map<String, DefaultListModel<CAData>> CAMapList = systemModelData.getCAMapList();
	private JComboBox combo;
	//CAListにすると、listの部分を全て変更する必要があるため、listにControlStatesのlistをいれる
	//private JList CAList;
	JScrollPane sp2 = new JScrollPane();

	public ControlActions() {

		// リストの初期化
		//森元がコメントアウト∩追加
		//listModel = AnalysisData.getInstance().getCAData();
		systemModelData.genComboBox();			// コンボボックスの生成
		combo = systemModelData.getCombo();	// コンボボックス取得
		combo.addActionListener(this);			// アクションリスナーに追加
		combo.setActionCommand("box");			// アクションコマンドをセット
		String name = (String)combo.getSelectedItem();	//コンボボックスで選択中の名前を取得
		listModel = CAMapList.get(name);
			
		//森元が追加
		//systemModelData = AnalysisData.getInstance().getSystemModelData();
		//CAMapList = systemModelData.getCAMapList();

		//コンポーネントの設置
		list = new JList(listModel);

		JScrollPane sp = new JScrollPane();
		sp.getViewport().setView(list);

		JLabel Title = new JLabel("Title: ");
		titleField = new JTextField();
		JLabel Note = new JLabel("Note: ");
		noteField = new JTextField();
		JButton AddButton = new JButton("Add");
		exp = new JLabel("");
		
		JButton UpButton = new JButton("↑");
		JButton DownButton = new JButton("↓");
		JButton DeleteButton = new JButton("Delete");

		AddButton.addActionListener(this);
		AddButton.setActionCommand("AddButton");
		UpButton.addActionListener(this);
		UpButton.setActionCommand("UpButton");
		DownButton.addActionListener(this);
		DownButton.setActionCommand("DownButton");
		DeleteButton.addActionListener(this);
		DeleteButton.setActionCommand("DeleteButton");
		

		TMGridBagLayout layout = new TMGridBagLayout(5, 11, 1, -1);
		setLayout(layout);

		add(new JLabel("　"), new TMGridBagConstraints(0, 0, 2, 1));
		add(new JLabel("Please input Control Actions title and note."), new TMGridBagConstraints(0, 1, 2, 1));
		add(Title, new TMGridBagConstraints(0, 2, 1, 1));
		add(titleField, new TMGridBagConstraints(1, 2, 4, 1));
		add(Note, new TMGridBagConstraints(0, 3, 1, 1));
		add(noteField, new TMGridBagConstraints(1, 3, 4, 1));
		add(AddButton, new TMGridBagConstraints(4, 4, 1, 1));
		add(new JLabel("　"), new TMGridBagConstraints(0, 5, 2, 1));
		add(new JLabel("CA list"), new TMGridBagConstraints(0, 6, 2, 1));
		//森元が一行コメントアウト
		//add(sp, new TMGridBagConstraints(0, 7, 5, 1));
		add(UpButton, new TMGridBagConstraints(2, 8, 1, 1));
		add(DownButton, new TMGridBagConstraints(3, 8, 1, 1));
		add(DeleteButton, new TMGridBagConstraints(4, 8, 1, 1));
		add(new JLabel("　"), new TMGridBagConstraints(0, 9, 2, 1));
		add(exp, new TMGridBagConstraints(0, 10, 2, 1));
		
		//森元が追加
		//コンボボックスを表示し、選択された値のリストを表示する
		add(new JLabel("Please select System model:"), new TMGridBagConstraints(2, 0, 1, 1));
		add(combo, new TMGridBagConstraints(3, 0, 1, 1));

		//CAListではなく、listに入れる
		//CAList = new JList(CAMapList.get(name));									//JListに追加
		//CAList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		//sp2.getViewport().setView(CAList);
		list = new JList(CAMapList.get(name));									//JListに追加
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		sp2.getViewport().setView(list);
		add(sp2, new TMGridBagConstraints(0, 7, 5, 1));
		//listModel = CAMapList.get(name);
		//ここまで森元が追加
		
		
		// リストがフォーカスされたときの処理
		list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting()) {
					// The user is still manipulating the selection.
					return;
				}
				Object obj = list.getSelectedValue();
				if (obj != null) {
					exp.setText(listModel.getElementAt(list.getSelectedIndex()).getString());
				}
			}
		});
	}

	public void actionPerformed(ActionEvent e) {
		String actionCommand = e.getActionCommand();

		// 追加ボタンが押された時の処理
		if (actionCommand.equals("AddButton")) {

			if (titleField.getText().length() > 0) {
				myData = new CAData();
				myData.setId("CA-" + (listModel.size() + 1));
				myData.setTitle(titleField.getText());
				myData.setNote(noteField.getText());

				listModel.addElement(myData);

				titleField.setText("");
				noteField.setText("");
				
				//森元が追加
				//CAMapListを同期させる
				systemModelData.setCAMapList((String)combo.getSelectedItem(), listModel);


				// データを同期させる
				analysisData.setCAData(listModel);
			}
		}
		
		//削除ボタンが押された時の処理
		if(actionCommand.equals("DeleteButton")) {
			if(list.getSelectedIndex() >= 0) {
				int index = list.getSelectedIndex();
				
				for(int i= list.getSelectedIndex(); i < listModel.size();i++) {
					listModel.getElementAt(i).setId("CA-" + i);
				}
				
				listModel.remove(list.getSelectedIndex());

				exp.setText("");
				
				if(index >=listModel.size())index--;
				list.setSelectedIndex(index);
				
				//森元が追加
				//CAMapListを同期させる
				systemModelData.setCAMapList((String)combo.getSelectedItem(), listModel);
				
				analysisData.setCAData(listModel);
			}
		}
		
		//↑ボタンが押された時の処理
		if(actionCommand.equals("UpButton")) {
			if(list.getSelectedIndex() >= 1) {
				int index = list.getSelectedIndex();
				CAData tmpData = new CAData();
				String tmpId;
				
				tmpData.set(listModel.getElementAt(index));
				
				listModel.getElementAt(index).set(listModel.getElementAt(index-1));
				listModel.getElementAt(index-1).set(tmpData);
				
				tmpId = listModel.getElementAt(index).getId();
				listModel.getElementAt(index).setId(listModel.getElementAt(index-1).getId());
				listModel.getElementAt(index-1).setId(tmpId);
				
				list.setSelectedIndex(index-1);
				
				//森元が追加
				//CAMapListを同期させる
				systemModelData.setCAMapList((String)combo.getSelectedItem(), listModel);

				
				analysisData.setCAData(listModel);
			}
		}
		
		//↓ボタンが押された時の処理
		if(actionCommand.equals("DownButton")) {
			if(listModel.size() > 1 && list.getSelectedIndex() >= 0 && list.getSelectedIndex() < listModel.size()-1) {
				int index = list.getSelectedIndex();
				CAData tmpData = new CAData();
				String tmpId;
				
				tmpData.set(listModel.getElementAt(index));
				
				listModel.getElementAt(index).set(listModel.getElementAt(index+1));
				listModel.getElementAt(index+1).set(tmpData);
				
				tmpId = listModel.getElementAt(index).getId();
				listModel.getElementAt(index).setId(listModel.getElementAt(index+1).getId());
				listModel.getElementAt(index+1).setId(tmpId);
				
				list.setSelectedIndex(index+1);
				
				//森元が追加
				//CAMapListを同期させる
				systemModelData.setCAMapList((String)combo.getSelectedItem(), listModel);

				
				analysisData.setCAData(listModel);
			}
		}

		//森元が追加
		//コンボボックスが選択された時の処理
		if(actionCommand.equals("box")) {
			String name = (String)combo.getSelectedItem();	//コンボボックスで選択中の名前を取得
			CAMapList = systemModelData.getCAMapList();//コンポーネント名をキーとするCAのリストを取得
			//CAListではなく、listに入れる
			//CAList = new JList(CAMapList.get(name));									//JListに追加
			//CAList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			//sp2.getViewport().setView(CAList);	//listの表示切り替え
			list = new JList(CAMapList.get(name));									//JListに追加
			list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			sp2.getViewport().setView(list);	//listの表示切り替え
			listModel = CAMapList.get(name);	//listModelを更新
		}
	}
}