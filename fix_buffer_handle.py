import sys

filename = 'app/src/main/java/ug/go/health/library/DevComm.java'
with open(filename, 'r') as f:
    lines = f.readlines()

new_lines = []
i = 0
while i < len(lines):
    line = lines[i]
    if 'm_bBufferHandle = true;' in line and i + 1 < len(lines) and 'if (m_nUARTReadLen <= 0)' in lines[i+1]:
        new_lines.append(line)
        new_lines.append('    		if (m_nUARTReadLen <= 0) {\n')
        new_lines.append('    			m_bBufferHandle = false;\n')
        new_lines.append('    			continue;\n')
        new_lines.append('    		}\n')
        i += 3 # skip the old if and continue
    else:
        new_lines.append(line)
        i += 1

with open(filename, 'w') as f:
    f.writelines(new_lines)
