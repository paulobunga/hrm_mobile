package ug.go.health.library;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.os.SystemClock;
import android.util.Log;
import android.widget.TextView;

import ug.go.health.ihrisbiometric.ScannerEventListener;
import ug.go.health.ihrisbiometric.StatusHandler;

public class ScannerLibrary {

    public static DevComm m_devComm;
    public static short m_dwCode;
    public static boolean m_bThreadWork;
    public static boolean m_bCmdDone;
    public static boolean m_bSendResult;

    boolean m_bParamGet;

    public byte[] m_TemplateData = new byte[DevComm.GD_MAX_RECORD_SIZE];
    byte[] m_TemplateData2 = new byte[DevComm.GD_MAX_RECORD_SIZE];

    int m_nTemplateSize = 0;
    int m_nImgWidth, m_nImgHeight;
    byte[] m_binImage, m_bmpImage;
    int m_nImageBufOffset = 0;
    String m_strPost;

    Runnable m_runEnableCtrl;
    ScannerEventListener m_eventListener;
    StatusHandler m_statusHandler;

    public ScannerLibrary(Activity parentActivity, ScannerEventListener eventListener) {
        m_bThreadWork = false;
        if (m_devComm == null) {
            m_devComm = new DevComm(parentActivity);
        }
        m_binImage = new byte[1024 * 100];
        m_bmpImage = new byte[1024 * 100];
        m_eventListener = eventListener;
        m_statusHandler = new StatusHandler();
    }

    public int init(Activity parentActivity, ScannerEventListener eventListener) {
        m_bThreadWork = false;
        if (m_devComm == null) {
            m_devComm = new DevComm(parentActivity);
        } else {
            m_devComm.DevComm_Init(parentActivity);
        }
        if (m_binImage == null) m_binImage = new byte[1024 * 100];
        if (m_bmpImage == null) m_bmpImage = new byte[1024 * 100];
        m_eventListener = eventListener;
        m_statusHandler = new StatusHandler();
        return 0;
    }

    public int OpenDevice(String p_szDevice, int p_nBaudrate) {
        if (m_devComm != null) {
            if (!m_devComm.IsInit()) {
                if (!m_devComm.OpenComm(p_szDevice, p_nBaudrate)) {
                    m_eventListener.onEvent("Failed init device!");
                    return 1;
                }
            }
            if (m_devComm.Run_TestConnection() == (short) DevComm.ERR_SUCCESS) {
                if (m_devComm.Run_GetDeviceInfo() == (short) DevComm.ERR_SUCCESS) {
                    m_eventListener.onEvent("Fingerprint scanner connected");
                    return 0;
                } else {
                    m_eventListener.onEvent("Can not connect to device!");
                    return 1;
                }
            } else {
                m_eventListener.onEvent("Can not connect to device!");
                m_devComm.CloseComm();
                return 1;
            }
        }
        return 1;
    }

    public int CloseDevice() {
        m_devComm.CloseComm();
        return 0;
    }

    public void StartSendThread() {
        m_bCmdDone = false;
        while (m_bThreadWork) {
            SystemClock.sleep(1);
        }
        new Thread(new Runnable() {
            public void run() {
                boolean w_blRet = false;
                m_bThreadWork = true;
                short w_wPrefix = (short) (((m_devComm.m_abyPacket[1] << 8) & 0x0000FF00) | (m_devComm.m_abyPacket[0] & 0x000000FF));
                if (w_wPrefix == (short) (DevComm.CMD_PREFIX_CODE)) {
                    if (m_dwCode != (short) (DevComm.CMD_FP_CANCEL_CODE)) {
                        if ((m_devComm.m_nConnected == 1) || (m_devComm.m_nConnected == 3))
                            w_blRet = m_devComm.UART_SendCommand(m_dwCode);
                    } else {
                        if ((m_devComm.m_nConnected == 1) || (m_devComm.m_nConnected == 3))
                            w_blRet = m_devComm.UART_ReceiveAck(m_dwCode, true);
                    }
                } else if (w_wPrefix == (short) (DevComm.CMD_DATA_PREFIX_CODE)) {
                    if ((m_devComm.m_nConnected == 1) || (m_devComm.m_nConnected == 3))
                        w_blRet = m_devComm.UART_SendDataPacket(m_dwCode);
                } else {
                    if (m_dwCode != (short) (DevComm.CMD_FEATURE_OF_CAPTURED_FP_CODE)) {
                        if ((m_devComm.m_nConnected == 1) || (m_devComm.m_nConnected == 3))
                            w_blRet = m_devComm.UART_ReceiveAck(m_dwCode, true);
                    } else {
                        if ((m_devComm.m_nConnected == 1) || (m_devComm.m_nConnected == 3))
                            w_blRet = m_devComm.UART_ReceiveDataPacket((short) DevComm.CMD_FEATURE_OF_CAPTURED_FP_CODE);
                    }
                }
                m_bSendResult = w_blRet;
                m_statusHandler.post(procRspPacket);
                m_bThreadWork = false;
            }
        }).start();
    }

    private void Run_Command_NP(short p_wCmd) {
        m_devComm.InitPacket(p_wCmd, true);
        m_devComm.AddCheckSum(true);
        m_dwCode = p_wCmd;
        StartSendThread();
    }

    private void Run_Command_1P(short p_wCmd, short p_wData) {
        m_devComm.InitPacket(p_wCmd, true);
        m_devComm.SetDataLen((short) 0x0002);
        m_devComm.SetCmdData(p_wData, true);
        m_devComm.AddCheckSum(true);
        m_dwCode = p_wCmd;
        StartSendThread();
    }

    public int Run_CmdEnroll(int p_nTmpNo) {
        if (!CheckInputTemplateNo(p_nTmpNo)) return 1;
        Run_Command_1P((short) DevComm.CMD_ENROLL_CODE, (short) p_nTmpNo);
        return 0;
    }

    public int Run_CmdIdentify() {
        m_strPost = "Input your finger";
        m_eventListener.onEvent(m_strPost);
        Run_Command_NP((short) DevComm.CMD_IDENTIFY_CODE);
        return 0;
    }

    public int Run_CmdIdentifyFree() {
        m_strPost = "Input your finger";
        m_eventListener.onEvent(m_strPost);
        Run_Command_NP((short) DevComm.CMD_IDENTIFY_FREE_CODE);
        return 0;
    }

    public int Run_CmdVerify(int p_nTmpNo) {
        if (!CheckInputTemplateNo(p_nTmpNo)) return 1;
        m_strPost = "Input your finger";
        m_eventListener.onEvent(m_strPost);
        Run_Command_1P((short) DevComm.CMD_VERIFY_CODE, (short) p_nTmpNo);
        return 0;
    }

    public int Run_CmdEnrollOneTime(int p_nTmpNo) {
        if (!CheckInputTemplateNo(p_nTmpNo)) return 1;
        m_strPost = "Input your finger";
        m_eventListener.onEvent(m_strPost);
        Run_Command_1P((short) DevComm.CMD_ENROLL_ONETIME_CODE, (short) p_nTmpNo);
        return 0;
    }

    public int Run_CmdChangeTemplate(int p_nTmpNo) {
        if (!CheckInputTemplateNo(p_nTmpNo)) return 1;
        Run_Command_1P((short) DevComm.CMD_CHANGE_TEMPLATE_CODE, (short) p_nTmpNo);
        return 0;
    }

    public int Run_CmdDeleteID(int p_nTmpNo) {
        if (!CheckInputTemplateNo(p_nTmpNo)) return 1;
        Run_Command_1P((short) DevComm.CMD_CLEAR_TEMPLATE_CODE, (short) p_nTmpNo);
        return 0;
    }

    public int Run_CmdGetEmptyID() {
        m_eventListener.onEvent("Checking slot...");
        Run_Command_NP((short) DevComm.CMD_GET_EMPTY_ID_CODE);
        return 0;
    }

    public int Run_CmdGetUserCount() {
        Run_Command_NP((short) DevComm.CMD_GET_ENROLL_COUNT_CODE);
        return 0;
    }

    public int Run_CmdDeleteAll() {
        Run_Command_NP((short) DevComm.CMD_CLEAR_ALLTEMPLATE_CODE);
        return 0;
    }

    public int Run_CmdReadTemplate(int p_nTmpNo) {
        if (!CheckInputTemplateNo(p_nTmpNo)) return 1;
        m_devComm.memset(m_TemplateData, (byte) 0, DevComm.GD_MAX_RECORD_SIZE);
        m_devComm.InitPacket((short) DevComm.CMD_READ_TEMPLATE_CODE, true);
        m_devComm.SetDataLen((short) 0x0002);
        m_devComm.SetCmdData((short) p_nTmpNo, true);
        m_devComm.AddCheckSum(true);
        m_dwCode = DevComm.CMD_READ_TEMPLATE_CODE;
        StartSendThread();
        return 0;
    }

    public boolean CheckInputTemplateNo(int p_nTmpNo) {
        if (p_nTmpNo > (DevComm.GD_MAX_RECORD_COUNT) || p_nTmpNo < 1) {
            m_eventListener.onEvent("Please input correct user id(1~" + (short) DevComm.GD_MAX_RECORD_COUNT + ")");
            return false;
        }
        return true;
    }

    private void DisplayResponsePacket(short p_nCode) {
        short w_nRet = m_devComm.MAKEWORD(m_devComm.m_abyPacket[6], m_devComm.m_abyPacket[7]);
        short w_nData = m_devComm.MAKEWORD(m_devComm.m_abyPacket[8], m_devComm.m_abyPacket[9]);
        short w_nData2 = m_devComm.MAKEWORD(m_devComm.m_abyPacket[10], m_devComm.m_abyPacket[11]);

        m_strPost = "";

        switch (p_nCode) {
            case (short) DevComm.CMD_CLEAR_TEMPLATE_CODE:
            case (short) DevComm.CMD_CLEAR_ALLTEMPLATE_CODE:
                if (w_nRet == (short) DevComm.ERR_SUCCESS) m_strPost = String.format("Result : Success Template Deleted No : %d", w_nData);
                else m_strPost = "Result : Fail Template Not Deleted " + GetErrorMsg(w_nData);
                break;
            case (short) DevComm.CMD_READ_TEMPLATE_CODE:
                if (w_nRet == (short) DevComm.ERR_SUCCESS) {
                    m_strPost = String.format("Result : Success Template No : %d", w_nData);
                    WriteTemplateFile(w_nData, m_TemplateData);
                } else m_strPost = "Result : Fail " + GetErrorMsg(w_nData);
                break;
            case (short) DevComm.CMD_WRITE_TEMPLATE_CODE:
                if (w_nRet == (short) DevComm.ERR_SUCCESS) m_strPost = String.format("Result : Success Template No : %d", w_nData);
                else m_strPost = "Result : Fail " + GetErrorMsg(w_nData) + (w_nData == DevComm.ERR_DUPLICATION_ID ? " " + w_nData2 : "");
                break;
            case (short) DevComm.CMD_GET_EMPTY_ID_CODE:
                if (w_nRet == (short) DevComm.ERR_SUCCESS) m_strPost = String.format("EMPTY_ID :: %d", w_nData);
                else m_strPost = "Result : Fail " + GetErrorMsg(w_nData);
                break;
            case (short) DevComm.CMD_VERIFY_CODE:
            case (short) DevComm.CMD_IDENTIFY_CODE:
            case (short) DevComm.CMD_IDENTIFY_FREE_CODE:
            case (short) DevComm.CMD_ENROLL_CODE:
            case (short) DevComm.CMD_ENROLL_ONETIME_CODE:
            case (short) DevComm.CMD_CHANGE_TEMPLATE_CODE:
                if (w_nRet == (short) DevComm.ERR_SUCCESS) {
                    switch (w_nData) {
                        case (short) DevComm.GD_NEED_RELEASE_FINGER: m_strPost = "Release your finger"; break;
                        case (short) DevComm.GD_NEED_FIRST_SWEEP: m_strPost = "Input your finger"; break;
                        case (short) DevComm.GD_NEED_SECOND_SWEEP: m_strPost = "Two More"; break;
                        case (short) DevComm.GD_NEED_THIRD_SWEEP: m_strPost = "One More"; break;
                        default: m_strPost = String.format("Result : Success Template No : %d", w_nData); break;
                    }
                } else {
                    m_strPost = "Result : Fail " + GetErrorMsg(w_nData);
                    if (w_nData == DevComm.ERR_DUPLICATION_ID) m_strPost += " " + w_nData2;
                }
                break;
            default: break;
        }

        if ((p_nCode == (short) DevComm.CMD_IDENTIFY_FREE_CODE)) {
            if (w_nRet == (short) DevComm.ERR_SUCCESS || (w_nData != DevComm.ERR_NOT_AUTHORIZED && w_nData != DevComm.ERR_FP_CANCEL && w_nData != DevComm.ERR_INVALID_OPERATION_MODE && w_nData != DevComm.ERR_ALL_TMPL_EMPTY)) {
                m_eventListener.onEvent(m_strPost);
                m_devComm.memset(m_devComm.m_abyPacket, (byte) 0, 64 * 1024);
                StartSendThread();
                return;
            }
        }
        if ((p_nCode == (short) DevComm.CMD_ENROLL_CODE) || (p_nCode == (short) DevComm.CMD_CHANGE_TEMPLATE_CODE)) {
            if (w_nRet == (short) DevComm.ERR_SUCCESS && (w_nData == DevComm.GD_NEED_RELEASE_FINGER || w_nData == DevComm.GD_NEED_FIRST_SWEEP || w_nData == DevComm.GD_NEED_SECOND_SWEEP || w_nData == DevComm.GD_NEED_THIRD_SWEEP)) {
                m_eventListener.onEvent(m_strPost);
                m_devComm.memset(m_devComm.m_abyPacket, (byte) 0, 64 * 1024);
                StartSendThread();
                return;
            }
        }
        if (w_nRet != (short) DevComm.ERR_SUCCESS && w_nData == DevComm.ERR_BAD_QUALITY) {
            m_eventListener.onEvent(m_strPost + " Again...");
            m_devComm.memset(m_devComm.m_abyPacket, (byte) 0, 64 * 1024);
            StartSendThread();
            return;
        }

        m_eventListener.onEvent(m_strPost);
        m_devComm.memset(m_devComm.m_abyPacket, (byte) 0, 64 * 1024);
        m_bCmdDone = true;
    }

    private String GetErrorMsg(short p_wErrorCode) {
        switch (p_wErrorCode & 0xFF) {
            case DevComm.ERR_VERIFY: return "Verify NG";
            case DevComm.ERR_IDENTIFY: return "Identify NG";
            case DevComm.ERR_EMPTY_ID_NOEXIST: return "Empty Template no Exist";
            case DevComm.ERR_BROKEN_ID_NOEXIST: return "Broken Template no Exist";
            case DevComm.ERR_TMPL_NOT_EMPTY: return "Template of this ID Already Exist";
            case DevComm.ERR_TMPL_EMPTY: return "This Template is Already Empty";
            case DevComm.ERR_INVALID_TMPL_NO: return "Invalid Template No";
            case DevComm.ERR_ALL_TMPL_EMPTY: return "All Templates are Empty";
            case DevComm.ERR_INVALID_TMPL_DATA: return "Invalid Template Data";
            case DevComm.ERR_DUPLICATION_ID: return "Duplicated ID :";
            case DevComm.ERR_BAD_QUALITY: return "Bad Quality Image";
            case DevComm.ERR_SMALL_LINES: return "Small line Image";
            case DevComm.ERR_TOO_FAST: return "Too fast swiping";
            case DevComm.ERR_TIME_OUT: return "Time Out";
            case DevComm.ERR_GENERALIZE: return "Fail to Generalize";
            case DevComm.ERR_NOT_AUTHORIZED: return "Device not authorized.";
            case DevComm.ERR_EXCEPTION: return "Exception Error";
            case DevComm.ERR_MEMORY: return "Memory Error";
            case DevComm.ERR_INVALID_PARAM: return "Invalid Parameter";
            case DevComm.ERR_NO_RELEASE: return "No Release Finger Fail";
            case DevComm.ERR_INTERNAL: return "Internal Error.";
            case DevComm.ERR_FP_CANCEL: return "Canceled.";
            case DevComm.ERR_INVALID_OPERATION_MODE: return "Invalid Operation Mode";
            case DevComm.ERR_NOT_SET_PWD: return "Password was not set.";
            case DevComm.ERR_FP_NOT_DETECTED: return "Finger is not detected.";
            case DevComm.ERR_ADJUST_SENSOR: return "Failed to adjust sensor.";
            default: return "Fail";
        }
    }

    public boolean WriteTemplateFile(int p_nUserID, byte[] pTemplate) {
        String w_szSaveDirPath = Environment.getExternalStorageDirectory().getAbsolutePath() + "/ihris_templates";
        File w_fpDir = new File(w_szSaveDirPath);
        if (!w_fpDir.exists()) w_fpDir.mkdirs();
        File w_fpTemplate = new File(w_szSaveDirPath + "/" + String.valueOf(p_nUserID) + ".fpt");
        try {
            FileOutputStream w_foTemplate = new FileOutputStream(w_fpTemplate);
            w_foTemplate.write(pTemplate, 0, m_nTemplateSize);
            w_foTemplate.close();
            m_strPost += "\nSaved file path = " + w_szSaveDirPath + "/" + String.valueOf(p_nUserID) + ".fpt";
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    Runnable procRspPacket = new Runnable() {
        public void run() {
            if (m_bSendResult == false) {
                m_strPost = "Comm Failure";
                m_eventListener.onEvent(m_strPost);
                m_bCmdDone = true;
                return;
            }
            short w_wCmd = (short) (((m_devComm.m_abyPacket[3] << 8) & 0x0000FF00) | (m_devComm.m_abyPacket[2] & 0x000000FF));
            DisplayResponsePacket(w_wCmd);
        }
    };
}
