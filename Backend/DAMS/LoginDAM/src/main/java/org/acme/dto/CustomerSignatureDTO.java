
package org.acme.dto;

public class CustomerSignatureDTO {

    private String accno;
    private String acctype;
    private String title;
    private String signature;
    private String capturedBy;
    private String certifiedBy;
    private String authorizedBy;
    private String customercategory;
    private String operatingmode;
    private String operatinginfo;
    private String limit;
    private String fin;
    private String nonfin;
    private String signinfo;
    private String signcategory;
    public String getAccno() {
        return accno;
    }
    public void setAccno(String accno) {
        this.accno = accno;
    }
    public String getAcctype() {
        return acctype;
    }
    public void setAcctype(String acctype) {
        this.acctype = acctype;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getSignature() {
        return signature;
    }
    public void setSignature(String signature) {
        this.signature = signature;
    }
    public String getCapturedBy() {
        return capturedBy;
    }
    public void setCapturedBy(String capturedBy) {
        this.capturedBy = capturedBy;
    }
    public String getCertifiedBy() {
        return certifiedBy;
    }
    public void setCertifiedBy(String certifiedBy) {
        this.certifiedBy = certifiedBy;
    }
    public String getAuthorizedBy() {
        return authorizedBy;
    }
    public void setAuthorizedBy(String authorizedBy) {
        this.authorizedBy = authorizedBy;
    }
    public String getCustomercategory() {
        return customercategory;
    }
    public void setCustomercategory(String customercategory) {
        this.customercategory = customercategory;
    }
    public String getOperatingmode() {
        return operatingmode;
    }
    public void setOperatingmode(String operatingmode) {
        this.operatingmode = operatingmode;
    }
    public String getOperatinginfo() {
        return operatinginfo;
    }
    public void setOperatinginfo(String operatinginfo) {
        this.operatinginfo = operatinginfo;
    }
    public String getLimit() {
        return limit;
    }
    public void setLimit(String limit) {
        this.limit = limit;
    }
    public String getFin() {
        return fin;
    }
    public void setFin(String fin) {
        this.fin = fin;
    }
    public String getNonfin() {
        return nonfin;
    }
    public void setNonfin(String nonfin) {
        this.nonfin = nonfin;
    }
    public String getSigninfo() {
        return signinfo;
    }
    public void setSigninfo(String signinfo) {
        this.signinfo = signinfo;
    }
    public String getSigncategory() {
        return signcategory;
    }
    public void setSigncategory(String signcategory) {
        this.signcategory = signcategory;
    }
    public CustomerSignatureDTO(String accno, String acctype, String title, String signature, String capturedBy,
            String certifiedBy, String authorizedBy, String customercategory, String operatingmode,
            String operatinginfo, String limit, String fin, String nonfin, String signinfo, String signcategory) {
        this.accno = accno;
        this.acctype = acctype;
        this.title = title;
        this.signature = signature;
        this.capturedBy = capturedBy;
        this.certifiedBy = certifiedBy;
        this.authorizedBy = authorizedBy;
        this.customercategory = customercategory;
        this.operatingmode = operatingmode;
        this.operatinginfo = operatinginfo;
        this.limit = limit;
        this.fin = fin;
        this.nonfin = nonfin;
        this.signinfo = signinfo;
        this.signcategory = signcategory;
    }
    @Override
    public String toString() {
        return "CustomerSignatureDTO [accno=" + accno + ", acctype=" + acctype + ", title=" + title + ", signature="
                + signature + ", capturedBy=" + capturedBy + ", certifiedBy=" + certifiedBy + ", authorizedBy="
                + authorizedBy + ", customercategory=" + customercategory + ", operatingmode=" + operatingmode
                + ", operatinginfo=" + operatinginfo + ", limit=" + limit + ", fin=" + fin + ", nonfin=" + nonfin
                + ", signinfo=" + signinfo + ", signcategory=" + signcategory + "]";
    }

}
