package ug.go.health.library;

import android.app.Activity;
import android.content.Context;
import android.hardware.usb.UsbManager;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import cn.wch.ch34xuartdriver.CH34xUARTDriver;
import android_serialport_api.ComBean;
import android_serialport_api.SerialHelper;
import android_serialport_api.SerialPortFinder;

public class DevComm {

    // Packet Prefix
    public static final int CMD_PREFIX_CODE = (0xAA55);
    public static final int RCM_PREFIX_CODE = (0x55AA);
    public static final int CMD_DATA_PREFIX_CODE = (0xA55A);
    public static final int RCM_DATA_PREFIX_CODE = (0x5AA5);

    // Command
    public static final int CMD_VERIFY_CODE = (0x0101);
    public static final int CMD_IDENTIFY_CODE = (0x0102);
    public static final int CMD_ENROLL_CODE = (0x0103);
    public static final int CMD_ENROLL_ONETIME_CODE = (0x0104);
    public static final int CMD_CLEAR_TEMPLATE_CODE = (0x0105);
    public static final int CMD_CLEAR_ALLTEMPLATE_CODE = (0x0106);
    public static final int CMD_GET_EMPTY_ID_CODE = (0x0107);
    public static final int CMD_GET_BROKEN_TEMPLATE_CODE = (0x0109);
    public static final int CMD_READ_TEMPLATE_CODE = (0x010A);
    public static final int CMD_WRITE_TEMPLATE_CODE = (0x010B);
    public static final int CMD_GET_FW_VERSION_CODE = (0x0112);
    public static final int CMD_FINGER_DETECT_CODE = (0x0113);
    public static final int CMD_FEATURE_OF_CAPTURED_FP_CODE = (0x011A);
    public static final int CMD_IDENTIFY_TEMPLATE_WITH_FP_CODE = (0x011C);
    public static final int CMD_SLED_CTRL_CODE = (0x0124);
    public static final int CMD_IDENTIFY_FREE_CODE = (0x0125);
    public static final int CMD_SET_DEVPASS_CODE = (0x0126);
    public static final int CMD_VERIFY_DEVPASS_CODE = (0x0127);
    public static final int CMD_GET_ENROLL_COUNT_CODE = (0x0128);
    public static final int CMD_CHANGE_TEMPLATE_CODE = (0x0129);
    public static final int CMD_UP_IMAGE_CODE = (0x012C);
    public static final int CMD_VERIFY_WITH_DOWN_TMPL_CODE = (0x012D);
    public static final int CMD_IDENTIFY_WITH_DOWN_TMPL_CODE = (0x012E);
    public static final int CMD_FP_CANCEL_CODE = (0x0130);
    public static final int CMD_ADJUST_SENSOR_CODE = (0x0137);
    public static final int CMD_IDENTIFY_WITH_IMAGE_CODE = (0x0138);
    public static final int CMD_VERIFY_WITH_IMAGE_CODE = (0x0139);
    public static final int CMD_SET_PARAMETER_CODE = (0x013A);
    public static final int CMD_EXIT_DEVPASS_CODE = (0x013B);
    public static final int CMD_TEST_CONNECTION_CODE = (0x0150);
    public static final int CMD_ENTERSTANDBY_CODE = (0x0155);
    public static final int RCM_INCORRECT_COMMAND_CODE = (0x0160);
    public static final int CMD_ENTER_ISPMODE_CODE = (0x0171);

    // Error Code
    public static final int ERR_SUCCESS = (0);
    public static final int ERR_FAIL = (1);
    public static final int ERR_CONTINUE = (2);
    public static final int ERR_COMM_FAIL = (3);
    public static final int ERR_VERIFY = (0x11);
    public static final int ERR_IDENTIFY = (0x12);
    public static final int ERR_TMPL_EMPTY = (0x13);
    public static final int ERR_TMPL_NOT_EMPTY = (0x14);
    public static final int ERR_ALL_TMPL_EMPTY = (0x15);
    public static final int ERR_EMPTY_ID_NOEXIST = (0x16);
    public static final int ERR_BROKEN_ID_NOEXIST = (0x17);
    public static final int ERR_INVALID_TMPL_DATA = (0x18);
    public static final int ERR_DUPLICATION_ID = (0x19);
    public static final int ERR_TOO_FAST = (0x20);
    public static final int ERR_BAD_QUALITY = (0x21);
    public static final int ERR_SMALL_LINES = (0x22);
    public static final int ERR_TIME_OUT = (0x23);
    public static final int ERR_NOT_AUTHORIZED = (0x24);
    public static final int ERR_GENERALIZE = (0x30);
    public static final int ERR_COM_TIMEOUT = (0x40);
    public static final int ERR_FP_CANCEL = (0x41);
    public static final int ERR_INTERNAL = (0x50);
    public static final int ERR_MEMORY = (0x51);
    public static final int ERR_EXCEPTION = (0x52);
    public static final int ERR_INVALID_TMPL_NO = (0x60);
    public static final int ERR_INVALID_PARAM = (0x70);
    public static final int ERR_NO_RELEASE = (0x71);
    public static final int ERR_INVALID_OPERATION_MODE = (0x72);
    public static final int ERR_NOT_SET_PWD = (0x74);
    public static final int ERR_FP_NOT_DETECTED = (0x75);
    public static final int ERR_ADJUST_SENSOR = (0x76);

    // Return Value
    public static final int GD_NEED_FIRST_SWEEP = (0xFFF1);
    public static final int GD_NEED_SECOND_SWEEP = (0xFFF2);
    public static final int GD_NEED_THIRD_SWEEP = (0xFFF3);
    public static final int GD_NEED_RELEASE_FINGER = (0xFFF4);
    public static final int GD_TEMPLATE_NOT_EMPTY = (0x01);
    public static final int GD_TEMPLATE_EMPTY = (0x00);
    public static final int GD_DETECT_FINGER = (0x01);
    public static final int GD_NO_DETECT_FINGER = (0x00);
    public static final int GD_DOWNLOAD_SUCCESS = (0xA1);

    // Packet
    public static final int MAX_DATA_LEN = (610); /*512*/
    public static final int CMD_PACKET_LEN = (22);
    public static final int IMAGE_RECEIVE_UINT = (498);
    public static final int DATA_SPLIT_UNIT = (498);
    public static final int ID_USER_TEMPLATE_SIZE = (498);

    // Template
    public static final int GD_MAX_RECORD_COUNT = (5000);
    public static final int GD_TEMPLATE_SIZE = (570);
    public static final int GD_RECORD_SIZE = (GD_TEMPLATE_SIZE);// + 2)	// CkeckSum len = 2
    public static final int GD_MAX_RECORD_SIZE = (900);

    // uart
    public static final int UART_COMM_TIMEOUT = (1500);

    public byte[] m_abyPacket = new byte[64 * 1024];
    public byte[] m_abyPacket2 = new byte[MAX_DATA_LEN + 10];

    private final Context mApplicationContext;
    private Activity m_parentActivity;

    // UART ch34xuartdriver
    private static final String UART_ACTION_USB_PERMISSION = "cn.wch.wchusbdriver.USB_PERMISSION";
    public static CH34xUARTDriver m_uartDriver;
    public byte[] m_pWriteBuffer;
    public byte[] m_pReadBuffer;
    public SerialBuf m_pSerialBuf;

    // Serial Port
    SerialPortFinder mSerialPortFinder;
    DispQueueThread DispQueue;
    SerialControl m_SerialPort;

    // Connection
    public volatile byte m_nConnected;    // 0 : Not Connected, 1 : UART, 2 : USB, 3 : ttyUART

    public DevComm(Activity parentActivity) {
        m_parentActivity = parentActivity;
        mApplicationContext = parentActivity.getApplicationContext();

        // UART Driver Init
        m_uartDriver = new CH34xUARTDriver((UsbManager) mApplicationContext.getSystemService(Context.USB_SERVICE), m_parentActivity, UART_ACTION_USB_PERMISSION);

        // Buffer Init
        m_nConnected = 0;
        m_pWriteBuffer = new byte[DevComm.MAX_DATA_LEN];
        m_pReadBuffer = new byte[DevComm.MAX_DATA_LEN];
        m_pSerialBuf = new SerialBuf();

        DispQueue = new DispQueueThread();
        DispQueue.start();
        m_SerialPort = new SerialControl();

        mSerialPortFinder = new SerialPortFinder();
    }

    public int DevComm_Init(Activity parentActivity) {
        m_nConnected = 0;
        m_pSerialBuf.ClearBuf();
        return 0;
    }

    public boolean IsInit() {
        return m_nConnected != 0;
    }

    public boolean OpenComm(String p_szDevice, int p_nBaudrate) {
        if (m_nConnected != 0)
            return false;

        if ("CH34xUART".equals(p_szDevice)) // UART
        {
            if (!m_uartDriver.ResumeUsbList()) {
                Toast.makeText(mApplicationContext, "Open UART device failed!", Toast.LENGTH_SHORT).show();
                m_uartDriver.CloseDevice();
                return false;
            } else {
                if (!m_uartDriver.UartInit()) {
                    Toast.makeText(mApplicationContext, "Initialize UART device failed!", Toast.LENGTH_SHORT).show();
                    return false;
                }

                if (!m_uartDriver.SetConfig(p_nBaudrate, (byte) 8, (byte) 1, (byte) 0, (byte) 0)) {
                    Toast.makeText(mApplicationContext, "Configuration UART device failed!", Toast.LENGTH_SHORT).show();
                    return false;
                }

                Toast.makeText(mApplicationContext, "Open UART device success!", Toast.LENGTH_SHORT).show();
                m_nConnected = 1;
                m_pSerialBuf.ClearBuf();
                new UART_ReadThread().start();
            }
        } else    // ttyUART
        {
            m_SerialPort.setPort(p_szDevice);
            m_SerialPort.setBaudRate(p_nBaudrate);
            try {
                m_SerialPort.open();
            } catch (SecurityException | IOException | InvalidParameterException e) {
                Toast.makeText(mApplicationContext, "Open ttyUART device failed!", Toast.LENGTH_SHORT).show();
                return false;
            }
            m_nConnected = 3;
        }

        return true;
    }

    public boolean CloseComm() {
        if (m_nConnected == 0) {
            return false;
        } else if (m_nConnected == 1)    // UART
        {
            m_uartDriver.CloseDevice();
            m_nConnected = 0;
        } else    // ttyUART
        {
            m_SerialPort.stopSend();
            m_SerialPort.close();
            m_nConnected = 0;
        }
        return true;
    }

    int Run_TestConnection() {
        boolean w_bRet;
        InitPacket((short) CMD_TEST_CONNECTION_CODE, true);
        AddCheckSum(true);
        w_bRet = Send_Command((short) CMD_TEST_CONNECTION_CODE);
        if (!w_bRet) return ERR_COMM_FAIL;
        if (GetRetCode() != ERR_SUCCESS) return ERR_FAIL;
        return ERR_SUCCESS;
    }

    int Run_GetDeviceInfo() {
        return ERR_SUCCESS;
    }

    public short GetRetCode() {
        return (short) (((m_abyPacket[7] << 8) & 0x0000FF00) | (m_abyPacket[6] & 0x000000FF));
    }

    public short GetDataLen() {
        return (short) (((m_abyPacket[5] << 8) & 0x0000FF00) | (m_abyPacket[4] & 0x000000FF));
    }

    public void SetDataLen(short p_wDataLen) {
        m_abyPacket[4] = (byte) (p_wDataLen & 0xFF);
        m_abyPacket[5] = (byte) (((p_wDataLen & 0xFF00) >> 8) & 0xFF);
    }

    public void SetDataLen2(short p_wDataLen) {
        m_abyPacket2[4] = (byte) (p_wDataLen & 0xFF);
        m_abyPacket2[5] = (byte) (((p_wDataLen & 0xFF00) >> 8) & 0xFF);
    }

    public void SetCmdData(short p_wData, boolean p_bFirst) {
        if (p_bFirst) {
            m_abyPacket[6] = (byte) (p_wData & 0xFF);
            m_abyPacket[7] = (byte) (((p_wData & 0xFF00) >> 8) & 0xFF);
        } else {
            m_abyPacket[8] = (byte) (p_wData & 0xFF);
            m_abyPacket[9] = (byte) (((p_wData & 0xFF00) >> 8) & 0xFF);
        }
    }

    public short GetCmdData(boolean p_bFirst) {
        if (p_bFirst) {
            return (short) (((m_abyPacket[7] << 8) & 0x0000FF00) | (m_abyPacket[6] & 0x000000FF));
        } else {
            return (short) (((m_abyPacket[9] << 8) & 0x0000FF00) | (m_abyPacket[8] & 0x000000FF));
        }
    }

    private short GetDataPacketLen() {
        return (short) (((m_abyPacket[5] << 8) & 0x0000FF00) | (m_abyPacket[4] & 0x000000FF) + 6);
    }

    void InitPacket(short p_wCmd, boolean p_bCmdData) {
        memset(m_abyPacket, (byte) 0, CMD_PACKET_LEN);
        if (p_bCmdData) {
            m_abyPacket[0] = (byte) (CMD_PREFIX_CODE & 0xFF);
            m_abyPacket[1] = (byte) (((CMD_PREFIX_CODE & 0xFF00) >> 8) & 0xFF);
        } else {
            m_abyPacket[0] = (byte) (CMD_DATA_PREFIX_CODE & 0xFF);
            m_abyPacket[1] = (byte) (((CMD_DATA_PREFIX_CODE & 0xFF00) >> 8) & 0xFF);
        }
        m_abyPacket[2] = (byte) (p_wCmd & 0xFF);
        m_abyPacket[3] = (byte) (((p_wCmd & 0xFF00) >> 8) & 0xFF);
    }

    void InitPacket2(short p_wCmd, boolean p_bCmdData) {
        memset(m_abyPacket2, (byte) 0, CMD_PACKET_LEN);
        if (p_bCmdData) {
            m_abyPacket2[0] = (byte) (CMD_PREFIX_CODE & 0xFF);
            m_abyPacket2[1] = (byte) (((CMD_PREFIX_CODE & 0xFF00) >> 8) & 0xFF);
        } else {
            m_abyPacket2[0] = (byte) (CMD_DATA_PREFIX_CODE & 0xFF);
            m_abyPacket2[1] = (byte) (((CMD_DATA_PREFIX_CODE & 0xFF00) >> 8) & 0xFF);
        }
        m_abyPacket2[2] = (byte) (p_wCmd & 0xFF);
        m_abyPacket2[3] = (byte) (((p_wCmd & 0xFF00) >> 8) & 0xFF);
    }

    short GetCheckSum(boolean p_bCmdData) {
        short w_wRet = 0;
        int w_wLen = p_bCmdData ? CMD_PACKET_LEN : GetDataPacketLen();
        for (int i = 0; i < w_wLen; i++) w_wRet += (m_abyPacket[i] & 0xFF);
        return w_wRet;
    }

    short AddCheckSum(boolean p_bCmdData) {
        short w_wRet = 0;
        int w_wLen = p_bCmdData ? CMD_PACKET_LEN : GetDataPacketLen();
        for (int i = 0; i < w_wLen; i++) w_wRet += (m_abyPacket[i] & 0xFF);
        m_abyPacket[w_wLen] = (byte) (w_wRet & 0xFF);
        m_abyPacket[w_wLen + 1] = (byte) (((w_wRet & 0xFF00) >> 8) & 0xFF);
        return w_wRet;
    }

    short AddCheckSum2(boolean p_bCmdData) {
        short w_wRet = 0;
        int w_wLen = p_bCmdData ? CMD_PACKET_LEN : GetDataPacketLen();
        for (int i = 0; i < w_wLen; i++) w_wRet += (m_abyPacket2[i] & 0xFF);
        m_abyPacket2[w_wLen] = (byte) (w_wRet & 0xFF);
        m_abyPacket2[w_wLen + 1] = (byte) (((w_wRet & 0xFF00) >> 8) & 0xFF);
        return w_wRet;
    }

    boolean CheckReceive(short p_wPrefix, short p_wCmd) {
        short w_wCheckSum;
        short w_wTmpPrefix = (short) (((m_abyPacket[1] << 8) & 0x0000FF00) | (m_abyPacket[0] & 0x000000FF));
        short w_wTmpCmd = (short) (((m_abyPacket[3] << 8) & 0x0000FF00) | (m_abyPacket[2] & 0x000000FF));
        if ((p_wPrefix != w_wTmpPrefix) || (p_wCmd != w_wTmpCmd)) return false;
        int w_wLen = (p_wPrefix == RCM_PREFIX_CODE) ? CMD_PACKET_LEN : GetDataPacketLen();
        w_wCheckSum = (short) (((m_abyPacket[w_wLen + 1] << 8) & 0x0000FF00) | (m_abyPacket[w_wLen] & 0x000000FF));
        return w_wCheckSum == GetCheckSum(p_wPrefix == RCM_PREFIX_CODE);
    }

    public boolean Send_Command(short p_wCmd) {
        if ((m_nConnected == 1) || (m_nConnected == 3)) return UART_SendCommand(p_wCmd);
        return false;
    }

    public boolean Send_DataPacket(short p_wCmd) {
        if ((m_nConnected == 1) || (m_nConnected == 3)) return UART_SendDataPacket(p_wCmd);
        return false;
    }

    public boolean Receive_DataPacket(short p_wCmd) {
        if ((m_nConnected == 1) || (m_nConnected == 3)) return UART_ReceiveDataPacket(p_wCmd);
        return false;
    }

    public boolean UART_SendCommand(short p_wCmd) {
        if (m_nConnected == 1) {
            if (m_uartDriver.WriteData(m_abyPacket, CMD_PACKET_LEN + 2) < 0) return false;
        } else if (m_nConnected == 3) {
            byte[] w_pData = new byte[CMD_PACKET_LEN + 2];
            System.arraycopy(m_abyPacket, 0, w_pData, 0, CMD_PACKET_LEN + 2);
            m_SerialPort.send(w_pData);
        }
        return UART_ReceiveAck(p_wCmd, true);
    }

    public boolean UART_SendCommand2(short wCMD) {
        if (m_nConnected == 1) {
            if (m_uartDriver.WriteData(m_abyPacket2, CMD_PACKET_LEN + 2) < 0) return false;
        } else if (m_nConnected == 3) {
            byte[] w_pData = new byte[CMD_PACKET_LEN + 2];
            System.arraycopy(m_abyPacket2, 0, w_pData, 0, CMD_PACKET_LEN + 2);
            m_SerialPort.send(w_pData);
        }
        return true;
    }

    public boolean UART_ReceiveAck(short p_wCmd, boolean p_bCmdData) {
        int w_nReadLen = 0;
        int w_nTotalLen = CMD_PACKET_LEN + 2;
        long w_nTime = System.currentTimeMillis();
        boolean w_bFirst = true;
        int w_nRet;
        int w_nUARTReadLen;
        int w_dwTimeOut = (p_wCmd == CMD_VERIFY_CODE || p_wCmd == CMD_IDENTIFY_CODE || p_wCmd == CMD_IDENTIFY_FREE_CODE || p_wCmd == CMD_ENROLL_CODE || p_wCmd == CMD_ENROLL_ONETIME_CODE || p_wCmd == CMD_CHANGE_TEMPLATE_CODE || p_wCmd == CMD_FEATURE_OF_CAPTURED_FP_CODE || p_wCmd == CMD_IDENTIFY_TEMPLATE_WITH_FP_CODE || p_wCmd == CMD_UP_IMAGE_CODE || p_wCmd == CMD_FINGER_DETECT_CODE) ? UART_COMM_TIMEOUT * 10 : UART_COMM_TIMEOUT;

        while (w_nReadLen < w_nTotalLen) {
            if (System.currentTimeMillis() - w_nTime > w_dwTimeOut) {
                m_pSerialBuf.ClearBuf();
                return false;
            }
            w_nUARTReadLen = m_pSerialBuf.GetPushedSize();
            if (w_nUARTReadLen <= 0) {
                try { Thread.sleep(10); } catch (InterruptedException e) {}
                continue;
            }
            if (w_bFirst) {
                if (m_pSerialBuf.FixData((byte) 0xAA, (byte) 0x55) < 0) continue;
                w_bFirst = false;
            }
            w_nRet = m_pSerialBuf.PopData(m_abyPacket, w_nReadLen, Math.min(w_nTotalLen - w_nReadLen, w_nUARTReadLen));
            w_nReadLen += w_nRet;
            w_nTime = System.currentTimeMillis();
        }
        return CheckReceive((short) (p_bCmdData ? RCM_PREFIX_CODE : RCM_DATA_PREFIX_CODE), p_wCmd);
    }

    public boolean UART_ReceiveAck2(short p_wCmd) {
        int w_nReadLen = 0;
        int w_nTotalLen = CMD_PACKET_LEN + 2;
        long w_nTime = System.currentTimeMillis();
        boolean w_bFirst = true;
        int w_nRet;
        while (w_nReadLen < w_nTotalLen) {
            if (System.currentTimeMillis() - w_nTime > UART_COMM_TIMEOUT) {
                m_pSerialBuf.ClearBuf();
                return false;
            }
            int w_nUARTReadLen = m_pSerialBuf.GetPushedSize();
            if (w_nUARTReadLen <= 0) {
                try { Thread.sleep(10); } catch (InterruptedException e) {}
                continue;
            }
            if (w_bFirst) {
                if (m_pSerialBuf.FixData((byte) 0xAA, (byte) 0x55) < 0) continue;
                w_bFirst = false;
            }
            w_nRet = m_pSerialBuf.PopData(m_abyPacket2, w_nReadLen, Math.min(w_nTotalLen - w_nReadLen, w_nUARTReadLen));
            w_nReadLen += w_nRet;
            w_nTime = System.currentTimeMillis();
        }
        return true;
    }

    public boolean UART_ReceiveDataAck(short p_wCmd) {
        int w_dwTimeOut = (p_wCmd == CMD_VERIFY_CODE || p_wCmd == CMD_IDENTIFY_CODE || p_wCmd == CMD_IDENTIFY_FREE_CODE || p_wCmd == CMD_ENROLL_CODE || p_wCmd == CMD_ENROLL_ONETIME_CODE || p_wCmd == CMD_CHANGE_TEMPLATE_CODE || p_wCmd == CMD_FEATURE_OF_CAPTURED_FP_CODE || p_wCmd == CMD_IDENTIFY_TEMPLATE_WITH_FP_CODE || p_wCmd == CMD_UP_IMAGE_CODE || p_wCmd == CMD_FINGER_DETECT_CODE) ? UART_COMM_TIMEOUT * 10 : UART_COMM_TIMEOUT;
        if (!UART_ReadDataN(m_abyPacket, 0, 6, w_dwTimeOut, true)) { m_pSerialBuf.ClearBuf(); return false; }
        if (!UART_ReadDataN(m_abyPacket, 6, GetDataLen() + 2, w_dwTimeOut, false)) { m_pSerialBuf.ClearBuf(); return false; }
        if (!CheckReceive((short) RCM_DATA_PREFIX_CODE, p_wCmd)) { m_pSerialBuf.ClearBuf(); return false; }
        return true;
    }

    public boolean UART_SendDataPacket(short p_wCmd) {
        if (m_nConnected == 1) {
            if (m_uartDriver.WriteData(m_abyPacket, GetDataLen() + 8) < 0) return false;
        } else if (m_nConnected == 3) {
            byte[] w_pData = new byte[GetDataLen() + 8];
            System.arraycopy(m_abyPacket, 0, w_pData, 0, GetDataLen() + 8);
            m_SerialPort.send(w_pData);
        }
        return UART_ReceiveDataAck(p_wCmd);
    }

    public boolean UART_ReceiveDataPacket(short p_wCmd) {
        return UART_ReceiveDataAck(p_wCmd);
    }

    public boolean UART_ReceiveData(short p_wCmd, int p_nDataLen, byte[] p_pBuffer) {
        int w_nReceivedCnt;
        for (w_nReceivedCnt = 0; w_nReceivedCnt < p_nDataLen; ) {
            int w_wPacketDataLen = Math.min(p_nDataLen - w_nReceivedCnt, MAX_DATA_LEN);
            if (!UART_ReceiveDataPacket(p_wCmd)) return false;
            System.arraycopy(m_abyPacket, 8, p_pBuffer, w_nReceivedCnt, GetDataLen() + 4);
            w_nReceivedCnt += w_wPacketDataLen;
        }
        return true;
    }

    boolean UART_ReadDataN(byte[] p_pData, int p_nStart, int p_nLen, int p_nTimeOut, boolean p_bFix) {
        int w_nTotalRecvLen = 0;
        long w_nTime = System.currentTimeMillis();
        boolean w_bFirst = true;
        while (w_nTotalRecvLen < p_nLen) {
            if (System.currentTimeMillis() - w_nTime > p_nTimeOut) { m_pSerialBuf.ClearBuf(); return false; }
            int w_nUARTReadLen = m_pSerialBuf.GetPushedSize();
            if (w_nUARTReadLen <= 0) {
                try { Thread.sleep(10); } catch (InterruptedException e) {}
                continue;
            }
            if (w_bFirst && p_bFix) {
                if (m_pSerialBuf.FixData((byte) 0xA5, (byte) 0x5A) < 0) continue;
                w_bFirst = false;
            } else if (w_bFirst) {
                w_bFirst = false;
            }
            int w_nRet = m_pSerialBuf.PopData(p_pData, p_nStart + w_nTotalRecvLen, Math.min(p_nLen - w_nTotalRecvLen, w_nUARTReadLen));
            w_nTotalRecvLen += w_nRet;
            w_nTime = System.currentTimeMillis();
        }
        return true;
    }

    public class UART_ReadThread extends Thread {
        public void run() {
            while (m_nConnected == 1) {
                byte[] w_pBuf = new byte[MAX_DATA_LEN];
                int w_nUARTReadLen = m_uartDriver.ReadData(w_pBuf, DevComm.MAX_DATA_LEN);
                if (w_nUARTReadLen > 0) {
                    while (m_pSerialBuf.PushData(w_pBuf, 0, w_nUARTReadLen) < 0) {
                        try { Thread.sleep(10); } catch (InterruptedException e) { break; }
                    }
                } else {
                    try { Thread.sleep(10); } catch (InterruptedException e) { break; }
                }
            }
        }
    }

    public void memset(byte[] p1, byte nValue, int nLen) { Arrays.fill(p1, 0, nLen, nValue); }
    public void memcpy(byte[] p1, byte[] p2, int nLen) { System.arraycopy(p2, 0, p1, 0, nLen); }
    public short MAKEWORD(byte low, byte high) { return (short) ((((high & 0x00FF) << 8) & 0x0000FF00) | (low & 0x000000FF)); }
    public byte LOBYTE(short s) { return (byte) (s & 0xFF); }
    public byte HIBYTE(short s) { return (byte) (((s & 0xFF00) >> 8) & 0xFF); }

    private class SerialControl extends SerialHelper {
        @Override
        protected void onDataReceived(final ComBean ComRecData) { DispQueue.AddQueue(ComRecData); }
    }

    private class DispQueueThread extends Thread {
        private Queue<ComBean> QueueList = new LinkedList<ComBean>();
        @Override
        public void run() {
            while (!isInterrupted()) {
                ComBean ComData;
                while ((ComData = QueueList.poll()) != null) {
                    while (m_pSerialBuf.PushData(ComData.bRec, 0, ComData.nSize) < 0) {
                        try { Thread.sleep(10); } catch (InterruptedException e) { break; }
                    }
                }
                try { Thread.sleep(10); } catch (InterruptedException e) { break; }
            }
        }
        public synchronized void AddQueue(ComBean ComData) { QueueList.add(ComData); }
    }
}
