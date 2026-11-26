library ieee;
use ieee.std_logic_1164.all;
use ieee.numeric_std.all;

entity aprioifn_v1_0 is
	generic (
		-- Users to add parameters here

		-- User parameters ends
		-- Do not modify the parameters beyond this line


		-- Parameters of Axi Slave Bus Interface S00_AXI
		C_S00_AXI_DATA_WIDTH	: integer	:= 32;
		C_S00_AXI_ADDR_WIDTH	: integer	:= 5
	);
	port (
		-- Users to add ports here
        SWITCH_art : in std_logic_vector(1 downto 0);
        PUSHB_art : in std_logic_vector(3 downto 0);
        LED_blu : out std_logic_vector(1 downto 0);
        LED_grn : out std_logic_vector(1 downto 0);
        LED_red : out std_logic_vector(1 downto 0);
        LED_hig : out std_logic_vector(3 downto 0);
        Dout4 : out std_logic_vector(3 downto 0);
        Din4 : in std_logic_vector(3 downto 0);
        adcCSq : out std_logic;
        adcSCLK : out std_logic;
        adcDo0 : in std_logic;
        adcDo1 : in std_logic;
        dacCSq : out std_logic;
        dacSCLK : out std_logic;
        dacDIN : out std_logic;
        IEnc_0 : in std_logic_vector(2 downto 0);
        IEnc_1 : in std_logic_vector(2 downto 0);
		-- User ports ends
		-- Do not modify the ports beyond this line


		-- Ports of Axi Slave Bus Interface S00_AXI
		s00_axi_aclk	: in std_logic;
		s00_axi_aresetn	: in std_logic;
		s00_axi_awaddr	: in std_logic_vector(C_S00_AXI_ADDR_WIDTH-1 downto 0);
		s00_axi_awprot	: in std_logic_vector(2 downto 0);
		s00_axi_awvalid	: in std_logic;
		s00_axi_awready	: out std_logic;
		s00_axi_wdata	: in std_logic_vector(C_S00_AXI_DATA_WIDTH-1 downto 0);
		s00_axi_wstrb	: in std_logic_vector((C_S00_AXI_DATA_WIDTH/8)-1 downto 0);
		s00_axi_wvalid	: in std_logic;
		s00_axi_wready	: out std_logic;
		s00_axi_bresp	: out std_logic_vector(1 downto 0);
		s00_axi_bvalid	: out std_logic;
		s00_axi_bready	: in std_logic;
		s00_axi_araddr	: in std_logic_vector(C_S00_AXI_ADDR_WIDTH-1 downto 0);
		s00_axi_arprot	: in std_logic_vector(2 downto 0);
		s00_axi_arvalid	: in std_logic;
		s00_axi_arready	: out std_logic;
		s00_axi_rdata	: out std_logic_vector(C_S00_AXI_DATA_WIDTH-1 downto 0);
		s00_axi_rresp	: out std_logic_vector(1 downto 0);
		s00_axi_rvalid	: out std_logic;
		s00_axi_rready	: in std_logic
	);
end aprioifn_v1_0;

architecture arch_imp of aprioifn_v1_0 is

	-- component declaration
	component aprioifn_v1_0_S00_AXI is
		generic (
		C_S_AXI_DATA_WIDTH	: integer	:= 32;
		C_S_AXI_ADDR_WIDTH	: integer	:= 5
		);
		port (
        uSWITCH_art : in std_logic_vector(1 downto 0);
        uPUSHB_art : in std_logic_vector(3 downto 0);
        uLED_blu : out std_logic_vector(1 downto 0);
        uLED_grn : out std_logic_vector(1 downto 0);
        uLED_red : out std_logic_vector(1 downto 0);
        uLED_hig : out std_logic_vector(3 downto 0);
        uDout4 : out std_logic_vector(3 downto 0);
        uDin4 : in std_logic_vector(3 downto 0);
        uadcCSq : out std_logic;
        uadcSCLK : out std_logic;
        uadcDo0 : in std_logic;
        uadcDo1 : in std_logic;
        udacCSq : out std_logic;
        udacSCLK : out std_logic;
        udacDIN : out std_logic;
        uIEnc_0 : in std_logic_vector(2 downto 0);
        uIEnc_1 : in std_logic_vector(2 downto 0);
		S_AXI_ACLK	: in std_logic;
		S_AXI_ARESETN	: in std_logic;
		S_AXI_AWADDR	: in std_logic_vector(C_S_AXI_ADDR_WIDTH-1 downto 0);
		S_AXI_AWPROT	: in std_logic_vector(2 downto 0);
		S_AXI_AWVALID	: in std_logic;
		S_AXI_AWREADY	: out std_logic;
		S_AXI_WDATA	: in std_logic_vector(C_S_AXI_DATA_WIDTH-1 downto 0);
		S_AXI_WSTRB	: in std_logic_vector((C_S_AXI_DATA_WIDTH/8)-1 downto 0);
		S_AXI_WVALID	: in std_logic;
		S_AXI_WREADY	: out std_logic;
		S_AXI_BRESP	: out std_logic_vector(1 downto 0);
		S_AXI_BVALID	: out std_logic;
		S_AXI_BREADY	: in std_logic;
		S_AXI_ARADDR	: in std_logic_vector(C_S_AXI_ADDR_WIDTH-1 downto 0);
		S_AXI_ARPROT	: in std_logic_vector(2 downto 0);
		S_AXI_ARVALID	: in std_logic;
		S_AXI_ARREADY	: out std_logic;
		S_AXI_RDATA	: out std_logic_vector(C_S_AXI_DATA_WIDTH-1 downto 0);
		S_AXI_RRESP	: out std_logic_vector(1 downto 0);
		S_AXI_RVALID	: out std_logic;
		S_AXI_RREADY	: in std_logic
		);
	end component aprioifn_v1_0_S00_AXI;

begin

-- Instantiation of Axi Bus Interface S00_AXI
aprioifn_v1_0_S00_AXI_inst : aprioifn_v1_0_S00_AXI
	generic map (
		C_S_AXI_DATA_WIDTH	=> C_S00_AXI_DATA_WIDTH,
		C_S_AXI_ADDR_WIDTH	=> C_S00_AXI_ADDR_WIDTH
	)
	port map (
        uSWITCH_art => SWITCH_art,
        uPUSHB_art  => PUSHB_art,
        uLED_blu    => LED_blu,
        uLED_grn    => LED_grn,
        uLED_red    => LED_red,
        uLED_hig    => LED_hig,
        uDout4    => Dout4,
        uDin4     => Din4,
        uadcCSq   => adcCSq,
        uadcSCLK  => adcSCLK,
        uadcDo0   => adcDo0,
        uadcDo1   => adcDo1,
        udacCSq   => dacCSq,
        udacSCLK  => dacSCLK,
        udacDIN   => dacDIN,
        uIEnc_0   => IEnc_0,
        uIEnc_1   => IEnc_1,
		S_AXI_ACLK	=> s00_axi_aclk,
		S_AXI_ARESETN	=> s00_axi_aresetn,
		S_AXI_AWADDR	=> s00_axi_awaddr,
		S_AXI_AWPROT	=> s00_axi_awprot,
		S_AXI_AWVALID	=> s00_axi_awvalid,
		S_AXI_AWREADY	=> s00_axi_awready,
		S_AXI_WDATA	=> s00_axi_wdata,
		S_AXI_WSTRB	=> s00_axi_wstrb,
		S_AXI_WVALID	=> s00_axi_wvalid,
		S_AXI_WREADY	=> s00_axi_wready,
		S_AXI_BRESP	=> s00_axi_bresp,
		S_AXI_BVALID	=> s00_axi_bvalid,
		S_AXI_BREADY	=> s00_axi_bready,
		S_AXI_ARADDR	=> s00_axi_araddr,
		S_AXI_ARPROT	=> s00_axi_arprot,
		S_AXI_ARVALID	=> s00_axi_arvalid,
		S_AXI_ARREADY	=> s00_axi_arready,
		S_AXI_RDATA	=> s00_axi_rdata,
		S_AXI_RRESP	=> s00_axi_rresp,
		S_AXI_RVALID	=> s00_axi_rvalid,
		S_AXI_RREADY	=> s00_axi_rready
	);

	-- Add user logic here

	-- User logic ends

end arch_imp;
