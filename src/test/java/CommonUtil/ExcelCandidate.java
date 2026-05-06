package CommonUtil;

import lombok.Data;

@Data
public class ExcelCandidate {

	private String name;
    private String phone;
    private String email;

    public ExcelCandidate(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }
	
}
