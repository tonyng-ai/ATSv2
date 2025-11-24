import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;

public class Ats1Trigger {

	
	public static void main (String[] args) {
		
		String ip = args[0];
		int port = Integer.parseInt(args[1]);
	
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
	    try {
			while (true) {
				System.out.print("(Press h for help): ");
				String name = reader.readLine();
				if (name.isEmpty() == false) {
					String[] ps = name.trim().split(" ");
					System.err.println("cmd len: "+ps.length);
					StringBuffer sb = new StringBuffer();
					if (ps[0].equalsIgnoreCase("h")) {
						System.err.println("new order [stk/fut/cash] \t\t\tchek new order for ats");
						System.err.println("modify order [stk/fut/cash] ordderid \t\tmodify an order");
						System.err.println("cancel order [stk/fut/cash] ordderid \t\tcancel an order");
						System.err.println("set order orderid status  \t\t\tset order status");
						System.err.println("shutdown \t\t\t\t\tshutdown ats");
						System.err.println("reload position [stk/fut/cash] accountDBID symbolID (year month)");
						continue;
					}
					else if (ps[0].equalsIgnoreCase("new")) {
						sb.append("New Order for ATS: "+ps[2].toUpperCase());
					}
					else if (ps[0].equalsIgnoreCase("modify")) {
						sb.append("Modify Order: "+ps[2].toUpperCase()+" "+ps[3]);
						
					}
					else if (ps[0].equalsIgnoreCase("cancel")) {
						sb.append("Cancel Order: "+ps[2].toUpperCase()+" "+ps[3]);
						
					}
					else if (ps[0].equalsIgnoreCase("set")) {
						sb.append("Set Order: ");
						
					}
					else if (ps[0].equalsIgnoreCase("shutdown")) {
						sb.append("Shutdown ATS:");
						
					}
					else if (ps[0].equalsIgnoreCase("reload")) {
						sb.append("Reload POS ATS: ");
						
					}
					else {
						System.err.println("unknow command: "+ps[0]);
						continue;
					}
					Socket sock = new Socket(ip,port);
					OutputStream outs = sock.getOutputStream();
					outs.write(sb.length()+1);
					outs.write(sb.toString().getBytes());
					sock.close();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.exit(0);
						
	}
}
