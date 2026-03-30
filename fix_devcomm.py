import sys
import re

filename = 'app/src/main/java/ug/go/health/library/DevComm.java'
with open(filename, 'r') as f:
    lines = f.readlines()

new_lines = []
for i in range(len(lines)):
    line = lines[i]

    # 1. Volatile variables
    if 'public int m_nUARTReadLen;' in line:
        line = line.replace('public int m_nUARTReadLen;', 'public volatile int m_nUARTReadLen;')
    elif 'public boolean m_bBufferHandle = false;' in line:
        line = line.replace('public boolean m_bBufferHandle = false;', 'public volatile boolean m_bBufferHandle = false;')
    elif 'public byte m_nConnected;' in line:
        line = line.replace('public byte m_nConnected;', 'public volatile byte m_nConnected;')

    # 2. Fix the inner wait loop in UART_ReceiveAck
    elif 'while (m_bBufferHandle)' in line and 'UART_ReceiveAck' in lines[i-15:i+5]:
        new_lines.append('    		while (m_bBufferHandle) {\n')
        new_lines.append('    			i++;\n')
        new_lines.append('    			if (i > 10000) break;\n')
        new_lines.append('    			Thread.yield();\n')
        new_lines.append('    		}\n')
        continue # skip original line
    elif 'if (i < 10000)' in line and 'while (m_bBufferHandle)' in lines[i-2]:
        continue # skip original break

    # 3. Fix the continue deadlock in UART_ReceiveAck
    elif 'if (m_nUARTReadLen <= 0)' in line and 'UART_ReceiveAck' in lines[i-20:i+5]:
        if 'm_bBufferHandle = true;' in lines[i-1] or 'm_bBufferHandle = true;' in lines[i-2]:
             new_lines.append('    		if (m_nUARTReadLen <= 0) {\n')
             new_lines.append('    			m_bBufferHandle = false;\n')
             new_lines.append('    			continue;\n')
             new_lines.append('    		}\n')
             continue

    # 4. Fix DispQueueThread wait loop
    elif 'while (m_bBufferHandle)' in line and 'DispQueueThread' in "".join(lines[i-20:i]):
        new_lines.append('		        	while (m_bBufferHandle) {\n')
        new_lines.append('		        		i++;\n')
        new_lines.append('		        		if (i > 10000) break;\n')
        new_lines.append('		        		Thread.yield();\n')
        new_lines.append('		        	}\n')
        continue
    elif 'if (i > 10000)' in line and 'while (m_bBufferHandle)' in lines[i-2]:
        continue # handled above

    new_lines.append(line)

with open(filename, 'w') as f:
    f.writelines(new_lines)
