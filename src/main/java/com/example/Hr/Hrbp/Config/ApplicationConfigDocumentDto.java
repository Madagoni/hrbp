package com.example.Hr.Hrbp.Config;

public class ApplicationConfigDocumentDto {
	
	
	private int id;
	private byte[] logo;
	private byte[] header;
	private byte[] footer;
	
	
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public byte[] getLogo() {
		return logo;
	}
	public void setLogo(byte[] logo) {
		this.logo = logo;
	}
	public byte[] getHeader() {
		return header;
	}
	public void setHeader(byte[] header) {
		this.header = header;
	}
	public byte[] getFooter() {
		return footer;
	}
	public void setFooter(byte[] footer) {
		this.footer = footer;
	}
	public ApplicationConfigDocumentDto(int id, byte[] logo, byte[] header, byte[] footer) {
		super();
		this.id = id;
		this.logo = logo;
		this.header = header;
		this.footer = footer;
	}
	public ApplicationConfigDocumentDto() {
		super();
	}
	
	
	
	
	

}
