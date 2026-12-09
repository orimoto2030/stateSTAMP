package UppaalCooperation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

import javax.swing.DefaultListModel;

import com.uppaal.model.core2.Document;
import com.uppaal.model.core2.Edge;
import com.uppaal.model.core2.Location;
import com.uppaal.model.core2.PrototypeDocument;
import com.uppaal.model.core2.Template;

import DataType.AnalysisData;
import DataType.ArrowComponent;
import DataType.BasicData;
import DataType.CAData;
import DataType.ComponentData;
import DataType.DeclarationData;
import DataType.ModelComponent;
import DataType.StateData;
import DataType.StateData.Transition;
import DataType.SystemModelData;
import DataType.UCAData;

// 森元が新規に追加
// データをxml形式に変換するクラス
public class ConvertToXML {
	AnalysisData analysisData = AnalysisData.getInstance();
	private DefaultListModel<StateData> stateDataList;
	private DefaultListModel<DeclarationData> declarationData;
	private SystemModelData systemModelData;
	 
	private PrototypeDocument prototype = new PrototypeDocument();
	private Document doc = null;
	private Template t;
	private Location l;
	private Edge e;
	
	private List<Location> locations = new ArrayList<Location>();
	private List<String> templates = new ArrayList<String>();
	
	
	public ConvertToXML()
	{
		doc = new Document(prototype);
		
		declarationData = analysisData.getDeclarationData();
		systemModelData = analysisData.getSystemModelData();
	}
	
	// 森元が追加
	// データからUPPAAL用XMLドキュメントを生成
	public void writeXML() {
		
		StateData sdata;
		DeclarationData ddata;
		// make document & add global declarations
		//WriteXMLForUPPAAL xml = new WriteXMLForUPPAAL();
		// add global declarations
		String declaration = "";
		for(int i = 0; i < declarationData.size(); i++){
			ddata = declarationData.get(i);
			String type = ddata.getType();
			Set<String> valueList = ddata.getValueList();
			declaration = declaration + type + " ";
			StringJoiner joiner = new StringJoiner(",");	//カンマ区切りでstringを生成できるらしい
			for(String value: valueList) {
				joiner.add(value);
			}
			declaration = declaration + joiner.toString() + "; ";
		}
		doc.setProperty("declaration", declaration);
		
		// add template & local declarations
		for(String key: systemModelData.getCSMapList().keySet()) {
			//xml.addTemplate(key);	// add template
			t = doc.createTemplate();	// add template
			templates.add(key);
			doc.insert(t, null).setProperty("name", key);
			// add local declarations
			String localDeclaration = "";
			DefaultListModel<DeclarationData> dDataListModel = systemModelData.getDeclarationMapList().get(key);
			for(int i = 0; i < dDataListModel.size(); i++) {
				DeclarationData dData = dDataListModel.get(i);
				String type = dData.getType();
				localDeclaration = localDeclaration + type + " ";
				StringJoiner joiner = new StringJoiner(",");	//カンマ区切りでstringを生成できるらしい
				for(String value2: dData.getValueList()) {
					joiner.add(value2);
				}
				localDeclaration = localDeclaration + joiner.toString() + "; ";
			}
			t.setProperty("declaration", localDeclaration);
			
			// add location & invariant
			DefaultListModel<StateData> value = systemModelData.getCSMapList().get(key);
			for(int i = 0; i < value.getSize(); i++) {
				String str = value.getElementAt(i).getString();
				String[] strlist = str.split("  ");	// 空白で分けて、0ではなく1番目が状態名 空白2つかも？
				
				//xml.addLocation(strlist[1]);	// add location あとで初期状態の設定も
				// add location
				l = t.createLocation();
				locations.add(l);
				t.insert(l, null).setProperty("name", strlist[1]);
				l.setProperty("x", 0);
				l.setProperty("y", 0);
				// 最初のlocationなら、initにする仮コード
				if(i == 0) {
					l.setProperty("init", true);
				}
				// add invariants
				sdata = value.getElementAt(i);
				if(sdata.getInvariants().size() > 0) {
					String invariants = sdata.getInvariants().get(0);
					for(int j = 1; j < sdata.getInvariants().size(); j++) {
						invariants = invariants + " && " + sdata.getInvariants().get(i);
					}
					l.setProperty("invariant", invariants);
				}
			}
			
			// add edge & condition
			// 全状態を探索
			for(int i = 0; i < value.getSize(); i++) {
				// 遷移があればエッジを生成
				Location l0 = locations.get(i);
				for(int j = 0; j < value.get(i).getTransitions().size(); j++) {
					Transition transition = value.get(i).getTransition(j);
					Location l1 = locations.get(transition.getNextState());
					e = t.createEdge();
					t.insert(e, l1);
					e.setSource(l0);
					e.setTarget(l1);

					// guardを追加
					if(transition.getGuards().size() > 0) {
						String guards = convertListToString(transition.getGuards());
						e.setProperty("guard", guards);
					}
					// updateを追加
					if(transition.getUpdates().size() > 0) {
						String updates = transition.getUpdates().get(0);
						for(int k = 1; k < transition.getUpdates().size(); k++) {
							updates = updates + ", " + transition.getUpdates().get(k);
						}
						e.setProperty("assignment", updates);
					}
					// syncを追加
					if(transition.getSyncs().size() > 0) {
						String syncs = transition.getSyncs().get(0);
						for(int k = 1; k < transition.getSyncs().size(); k++) {
							syncs = syncs + ", " + transition.getSyncs().get(k);
						}
						e.setProperty("synchronisation", syncs);
					}
				}
			}
		}
		
		
		
		doc.setProperty("system", createSystemDeclarations());

		//Then the model can be saved into an XML file: 
		try {
			doc.save("/home/m5261136/Documents/graduation_thesis/uppaalModel/created1.xml");
		} catch (IOException err) {
			err.printStackTrace(System.err);
		}
	}
	
	public Document getDocument() {
		return doc;
	}
	
	// guardなどのlistを、"guard1 && guard2 && ..."といったStringに変換
	// updateはカンマ区切りだし、guardも&&じゃなくて||の可能性があるため、修正必要
	private String convertListToString(List<String> data) {
		String str = data.get(0);	//最初のデータはそのまま入れる
		
		for(int i = 1; i < data.size(); i++) {
			str = str + " && " + data.get(i);
		}
		
		return str;
	}
	
	// System declarations用String生成
	private String createSystemDeclarations() {
		String systemDeclaration = "t0 = " + templates.get(0) + "();\n";
		for(int i = 1; i < templates.size(); i++) {
			systemDeclaration = systemDeclaration + "t" + i + " = " + templates.get(i) + "();\n";
		}
		systemDeclaration = systemDeclaration + "system " + "t0";
		for(int i = 1; i < templates.size(); i++) {
			systemDeclaration = systemDeclaration + ", t" + i + " ";
		}
		systemDeclaration = systemDeclaration + ";";
		
		return systemDeclaration;
	}
}
