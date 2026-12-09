package DataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//森元が追加
//チャネルやクロック、変数などを持つクラス
public class DeclarationData{
	
	private String type;
	private Set<String> values;
	
	public DeclarationData() {
		this.type = "";
		values = new HashSet<String>();
	}
	
	public String getType() {
		return type;
	}
	
	public void setType(String type) {
		this.type = type;
	}
	
	public Set<String> getValueList(){
		return values;
	}
	
	public void addValueList(String value) {
		values.add(value);
	}

}
