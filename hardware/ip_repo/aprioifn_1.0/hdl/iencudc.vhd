----------------------------------------------------------------------------------
-- Company:			Univ. Bremerhaven
-- Engineer: 		Kai Mueller
-- 
-- Create Date:    16:08:02 11/02/2019
-- Design Name: 
-- Module Name:    iencudc - Behavioral 
--
-- Revision: 
-- Revision 2 - Modified CPctrl source
----------------------------------------------------------------------------------
library IEEE;
use IEEE.STD_LOGIC_1164.ALL;
use IEEE.NUMERIC_STD.ALL;

-- Uncomment the following library declaration if instantiating
-- any Xilinx primitives in this code.
library UNISIM;
use UNISIM.VComponents.all;

entity iencudc is
	generic(IECTR_size : integer := 20);
    Port ( iclk : in  STD_LOGIC;
           iresetn : in  STD_LOGIC;
           iclear : in  STD_LOGIC;
           tra : in  STD_LOGIC;
           trb : in  STD_LOGIC;
           latchp : in  STD_LOGIC;
           impreg : out  STD_LOGIC_VECTOR (IECTR_size-1 downto 0));
end iencudc;

architecture Mixed of iencudc is

subtype register_imp is signed(IECTR_size-1 downto 0);

signal  a0_0, a0_1, b0_0, b0_1 : std_logic;
signal  up_pulse, dn_pulse : std_logic;
signal  ictr, imp_buf : register_imp;

begin
	a0_ff: FD
	generic map (INIT => '0')
	port map (Q => a0_0,
	C => iclk,
	D => tra );

	a1_ff: FD
	generic map (INIT => '0')
	port map (Q => a0_1,
	C => iclk,
	D => a0_0 );

	b0_ff: FD
	generic map (INIT => '0')
	port map (Q => b0_0,
	C => iclk,
	D => trb );

	b1_ff: FD
	generic map (INIT => '0')
	port map (Q => b0_1,
	C => iclk,
	D => b0_0 );

	updet_lut: LUT4
	generic map (INIT => X"2814")
	port map( I0 => a0_1,
      	    I1 => a0_0,
         	 I2 => b0_1,
           	 I3 => b0_0,
             O => up_pulse );

	dwndet_lut: LUT4
	generic map (INIT => X"4182")
	port map( I0 => a0_1,
      	    I1 => a0_0,
         	 I2 => b0_1,
             I3 => b0_0,
         	 O => dn_pulse );
 
   impreg <= std_logic_vector(imp_buf);

	seq_fsm: PROCESS(iclk)
	BEGIN
		IF rising_edge(iclk) THEN
			IF iresetn='0' OR iclear='1' THEN
				ictr <= (others => '0');
			ELSE
				IF latchp='1' THEN
					imp_buf <= ictr;
				END IF;
				IF up_pulse='1' THEN
					ictr <= ictr + 1;
				ELSIF dn_pulse='1' THEN
					ictr <= ictr - 1;
				END IF;
			END IF;
		END IF;
	END PROCESS seq_fsm;

end Mixed;