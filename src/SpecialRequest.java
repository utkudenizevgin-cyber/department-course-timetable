public class SpecialRequest {
    private final String type,sessionId,value,priority;
    public SpecialRequest(String type,String sessionId,String value,String priority){this.type=type;this.sessionId=sessionId;this.value=value;this.priority=priority;}
    public String getType(){return type;}
    public String getSessionId(){return sessionId;}
    public String getValue(){return value;}
    public boolean mandatory(){return priority.equalsIgnoreCase("MANDATORY");}
}
