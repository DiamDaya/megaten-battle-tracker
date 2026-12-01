package app.megaten;

import app.megaten.model.EnemyData;
import app.megaten.pine.PineClient;
import app.megaten.pine.PineException;
import app.megaten.pine.TCP;
import app.megaten.pine.TCPDefault;
import app.megaten.pine.utils.u16;
import app.megaten.pine.utils.u32;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Controller {
    private TCP tcp;
    private PineClient client;
    private String game;
    private boolean showMP = false;
    private boolean showSkills = false;

    public Controller() {}

    public void connect() throws Exception {
        if(client==null) {
            try {
                if(tcp==null)
                    client = new PineClient(TCPDefault.PCSX2);
                else
                    client = new PineClient(tcp);
            } catch (PineException e) {
                throw new Exception();
            }
        }
    }

    public void changeSlot(int value) throws Exception {
        try {
            u16 slot = new u16(value);
            tcp = new TCP("127.0.0.1", slot);
            if(client!=null) client.close();
        } catch (PineException e) {
            throw new Exception(e.getMessage());
        }
    }

    public void setGame(String game) {
        this.game = game;
    }

    public boolean verifyGameConnected() {
        try {
            String serial = client.getGameSerial();
            switch (game) {
                case "DDS":
                    return serial.equals("SLUS-20974");
                default:
                    return false;
            }
        } catch(PineException e) {
            return false;
        }
    }

    public boolean verifyInBattle() {
        try {
            switch (game) {
                case "DDS":
                    u32 battlePointerMemAdd = new u32(0x00_3b_b2_e4);
                    byte[] battlePointerBytes = client.read32Bit(battlePointerMemAdd);
                    int battlePointerValue = ByteBuffer.wrap(battlePointerBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
                    return battlePointerValue!=0;
                default:
                    return false;
            }
        } catch (PineException e) {
            return false;
        }
    }

    public boolean getShowMP() {
        return showMP;
    }

    public void setShowMP(boolean value) {
        showMP = value;
    }

    public boolean getShowSkills() {
        return showSkills;
    }

    public void setShowSkills(boolean value) {
        showSkills = value;
    }

    public ArrayList<EnemyData> getEnemyData() {
        try {
            ArrayList<EnemyData> enemyDataArray = new ArrayList<>();
            switch (game) {
                case "DDS":
                    u32 battlePointerMemAdd = new u32(0x00_3b_b2_e4);
                    byte[] battlePointerBytes = client.read32Bit(battlePointerMemAdd);
                    int battlePointerValue = ByteBuffer.wrap(battlePointerBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
                    u32 enemyPointerMemAddress = new u32(battlePointerValue+0x228);
                    byte[] enemyPointerBytes = client.read32Bit(enemyPointerMemAddress);
                    int enemyPointerValue = ByteBuffer.wrap(enemyPointerBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
                    for(int i=0;i<9;i++) {
                        u32 enemyIDMemAddress = new u32(enemyPointerValue+0x124);
                        byte[] enemyIDBytes = client.read16Bit(enemyIDMemAddress);
                        int enemyID = ByteBuffer.wrap(enemyIDBytes).order(ByteOrder.LITTLE_ENDIAN).getShort();
                        if(enemyID!=0) {
                            EnemyData enemyData = new EnemyData();
                            enemyData.setId(enemyID);
                            InputStream namesInputStream = getClass().getResourceAsStream("/app/megaten/DDS-EnemyList.txt");
                            if(namesInputStream!=null) {
                                BufferedReader namesReader = new BufferedReader(new InputStreamReader(namesInputStream, StandardCharsets.UTF_8));
                                String enemyName = namesReader.readAllLines().get(enemyID - 1);
                                enemyData.setName(enemyName);
                                namesInputStream.close();
                            }
                            u32 enemyHPMemAddress = new u32(enemyPointerValue+0x126);
                            byte[] enemyHPBytes = client.read16Bit(enemyHPMemAddress);
                            int enemyHP = ByteBuffer.wrap(enemyHPBytes).order(ByteOrder.LITTLE_ENDIAN).getShort();
                            if(enemyHP==0)
                                continue;
                            enemyData.setHP(enemyHP);
                            if(showSkills) {
                                ArrayList<String> skills = new ArrayList<>();
                                InputStream skillsInputStream = getClass().getResourceAsStream("/app/megaten/DDS-Skills.txt");
                                List<String> skillNames = null;
                                if (skillsInputStream!=null) {
                                    BufferedReader skillNameReader = new BufferedReader(new InputStreamReader(skillsInputStream, StandardCharsets.UTF_8));
                                    skillNames = skillNameReader.readAllLines();
                                    skillsInputStream.close();
                                }
                                for(int j=0;j<8;j++) {
                                    u32 enemySkillMemAddress = new u32(enemyPointerValue+0x142+j*2);
                                    byte[] enemySkillBytes = client.read16Bit(enemySkillMemAddress);
                                    int enemySkillID = ByteBuffer.wrap(enemySkillBytes).order(ByteOrder.LITTLE_ENDIAN).getShort();
                                    if(enemySkillID==0)
                                        break;
                                    if(skillNames!=null) {
                                        String skillName = skillNames.get(enemySkillID - 1);
                                        skills.add(skillName);
                                    }
                                }
                                enemyData.setSkills(skills);
                            }
                            enemyDataArray.add(enemyData);
                        }
                        enemyPointerMemAddress = new u32(enemyPointerValue+0x344);
                        enemyPointerBytes = client.read32Bit(enemyPointerMemAddress);
                        enemyPointerValue = ByteBuffer.wrap(enemyPointerBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();
                    }
            }
            Collections.reverse(enemyDataArray);
            return enemyDataArray;
        } catch (PineException | IOException e) {
            return new ArrayList<>();
        }
    }

    public void close() {
        if(client!=null)
            try {
                client.close();
            } catch (PineException e) {
                throw new RuntimeException(e);
            }
    }

}
