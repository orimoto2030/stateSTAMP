package UppaalCooperation;

import java.io.IOException;
import java.util.ArrayList;

import com.uppaal.engine.CannotEvaluateException;
import com.uppaal.engine.Engine;
import com.uppaal.engine.EngineException;
import com.uppaal.engine.EngineStub;
import com.uppaal.engine.Problem;
import com.uppaal.engine.QueryFeedback;
import com.uppaal.engine.QueryResult;
import com.uppaal.model.core2.Document;
import com.uppaal.model.core2.Query;
import com.uppaal.model.system.SystemEdge;
import com.uppaal.model.system.UppaalSystem;
import com.uppaal.model.system.symbolic.SymbolicState;
import com.uppaal.model.system.symbolic.SymbolicTransition;

public class RunVerification {
	Engine engine = new Engine();
	ArrayList<Problem> problems = new ArrayList<Problem>();
	UppaalSystem system;
	
	public RunVerification() {
		engine.setServerPath("/home/m5261136/Documents/graduation_thesis/uppaal64-4.1.25-5/bin-Linux/server");

		try {
			engine.connect();
		} catch (EngineException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public SymbolicState verification(Document doc) {
		try {
			system = engine.getSystem(doc, problems);
			
		} catch (EngineException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		SymbolicState state = null;
		try {
			state = engine.getInitialState(system);
		} catch (EngineException | CannotEvaluateException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		/* ランダムに実行しているだけで、検証はしていない。
		while (state != null) {
		      ArrayList<SymbolicTransition> trans = null;
			try {
				trans = engine.getTransitions(system, state);
			} catch (EngineException | CannotEvaluateException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		      SymbolicTransition tr = trans.get((int)Math.floor(Math.random()*trans.size()));
		      if (tr.getSize()==0) { // transition without edges, something special:
		          System.out.println(tr.getEdgeDescription());
		      } else { // one or more edges involved:
		          System.out.print("(");
		          for (SystemEdge e: tr.getEdges()) {
		              System.out.print(e.getProcessName()+": "
		                  + e.getEdge().getName()+", ");
		          }
		          System.out.println(")");
		      }
		      state = tr.getTarget(); // deadlock "transitions" will give null
		 }
		*/
		
		Query query = new Query("A[](t0.total > 29 imply t0.finish)", "");
		QueryFeedback qf = null;
		QueryResult qr = null;
		try {
			System.out.println(engine.getOptionsInfo());
		} catch (EngineException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		EngineSettings options = engine.getOptions().get().getDefaultSettings();
		options.addSetting("-S", "1");
		options.addSetting("--state-representation", "0");
		options.addSetting("--diagnostic", "0");
		options.addSetting("--extrapolation", "0");
		// Add remaining options here

		engine.setOptionSettings(options);
		engine.query(system, query, qf);

		try {
			qr = engine.query(system, "statistical 0.01 0.01 0.05 0.05 0.05 0.9 1.1 0.0 0.0 1280.0 0.01", query, qf);
			System.out.println(qr);
		} catch (EngineException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return state;
	}

}
