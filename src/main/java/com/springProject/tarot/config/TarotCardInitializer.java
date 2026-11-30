package com.springProject.tarot.config;

import com.springProject.tarot.entity.TarotCard;
import com.springProject.tarot.repository.TarotCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TarotCardInitializer implements CommandLineRunner {

    private final TarotCardRepository tarotCardRepository;

    @Override
    public void run(String... args) {
        if (tarotCardRepository.count() > 0) return;

        tarotCardRepository.saveAll(List.of(
            // ── 연애운: 그사람과 잘될까? ──
            c("lw_001","Moonlit Bond","달빛의 인연","연애운","그사람과 잘될까?","운명,연결,인연","달빛 아래 맺어진 인연, 이어질 운명이 보여요","love_will","love"),
            c("lw_002","Star Promise","별의 약속","연애운","그사람과 잘될까?","약속,미래,기대","별들이 속삭이는 미래, 함께할 시간이 기다려요","love_will","love"),
            c("lw_003","Twin Flames","쌍둥이 불꽃","연애운","그사람과 잘될까?","강렬,열정,끌림","서로를 향한 강렬한 끌림이 불꽃처럼 타올라요","love_will","love"),
            c("lw_004","Red Thread","붉은 실","연애운","그사람과 잘될까?","운명,필연,이어짐","보이지 않는 붉은 실이 두 사람을 이어주고 있어요","love_will","love"),
            c("lw_005","Mirror Heart","마음의 거울","연애운","그사람과 잘될까?","진심,반영,감정","서로의 마음이 거울처럼 맞닿아 있는 순간이에요","love_will","love"),
            c("lw_006","Love's Gate","사랑의 문","연애운","그사람과 잘될까?","새 시작,기회,열림","사랑의 문이 열리고 있어요, 용기를 내보세요","love_will","love"),

            // ── 연애운: 두근두근 썸씽 ──
            c("ls_001","Pink Dawn","핑크빛 새벽","연애운","두근두근 썸씽","설렘,시작,기대","설레는 감정이 새벽빛처럼 피어오르고 있어요","love_something","love"),
            c("ls_002","Shy Star","수줍은 별","연애운","두근두근 썸씽","수줍음,내면,숨겨진 마음","아직 말하지 못한 마음이 별처럼 반짝이고 있어요","love_something","love"),
            c("ls_003","Butterfly Kiss","나비의 입맞춤","연애운","두근두근 썸씽","가벼움,자유,순간","나비처럼 가볍고 달콤한 감정이 날아다니고 있어요","love_something","love"),
            c("ls_004","Sweet Secret","달콤한 비밀","연애운","두근두근 썸씽","비밀,두근거림,설렘","달콤한 비밀이 가슴 속에서 두근두근 살아나요","love_something","love"),
            c("ls_005","Petal Oracle","꽃잎의 신탁","연애운","두근두근 썸씽","결정,답,운명","꽃잎이 하나씩 떨어지며 마음의 답을 알려줘요","love_something","love"),
            c("ls_006","Purple Mist","보라빛 안개","연애운","두근두근 썸씽","신비,가능성,불분명","아직 안개 속이지만 아름다운 가능성이 담겨 있어요","love_something","love"),

            // ── 연애운: 오늘의 연애운 ──
            c("lt_001","Dawn Romance","새벽의 로맨스","연애운","오늘의 연애운","새로운 만남,시작,설렘","오늘 하루 새로운 인연의 기운이 감돌고 있어요","love_today","love"),
            c("lt_002","Moon Whisper","달의 속삭임","연애운","오늘의 연애운","감정,직감,마음","달이 속삭이는 오늘의 연애 기운에 귀 기울여요","love_today","love"),
            c("lt_003","Rose & Thorn","장미와 가시","연애운","오늘의 연애운","조심,주의,양면성","아름다움 속에 조심해야 할 순간이 있을 수 있어요","love_today","love"),
            c("lt_004","Starfall","별의 소나기","연애운","오늘의 연애운","행운,풍요,넘침","별이 쏟아지는 날, 연애 운이 활짝 피어나요","love_today","love"),
            c("lt_005","Velvet Night","벨벳 밤","연애운","오늘의 연애운","로맨틱,분위기,감성","벨벳처럼 부드러운 밤이 로맨틱한 기운을 가져다줘요","love_today","love"),
            c("lt_006","Crystal Heart","수정 심장","연애운","오늘의 연애운","순수,투명,진실","맑은 수정처럼 순수한 마음이 오늘의 연애를 빛내요","love_today","love"),

            // ── 연애운: 짝사랑 고백해도 될까? ──
            c("lc_001","Brave Heart","용기의 심장","연애운","짝사랑 고백해도 될까?","용기,결단,행동","지금이 바로 용기를 내야 할 순간이에요","love_confession","love"),
            c("lc_002","Silent Star","침묵의 별","연애운","짝사랑 고백해도 될까?","기다림,인내,때를 기다림","아직은 때가 아닐 수 있어요, 조금 더 기다려봐요","love_confession","love"),
            c("lc_003","Thunder Kiss","천둥 키스","연애운","짝사랑 고백해도 될까?","충동,즉흥,강렬","번개처럼 지금 바로 마음을 전해보는 건 어떨까요?","love_confession","love"),
            c("lc_004","Gentle Wind","부드러운 바람","연애운","짝사랑 고백해도 될까?","부드럽게,조심스럽게,천천히","바람처럼 부드럽게, 천천히 마음을 전해보세요","love_confession","love"),
            c("lc_005","Crossroads Moon","갈림길의 달","연애운","짝사랑 고백해도 될까?","선택,기로,결정","선택의 갈림길에 서 있어요, 마음이 이끄는 길로 가세요","love_confession","love"),
            c("lc_006","Love Arrow","사랑의 화살","연애운","짝사랑 고백해도 될까?","직진,솔직함,표현","큐피드의 화살처럼 솔직하게 마음을 쏘아보세요","love_confession","love"),

            // ── 재물운: 오늘의 재물운 ──
            c("mt_001","Golden Sun","황금 태양","재물운","오늘의 재물운","풍요,성공,밝음","황금빛 태양이 오늘 재물 운을 환하게 비춰줘요","money_today","money"),
            c("mt_002","Coin Tower","동전의 탑","재물운","오늘의 재물운","축적,안정,쌓임","차곡차곡 쌓이는 재물의 기운이 흐르고 있어요","money_today","money"),
            c("mt_003","Empty Purse","빈 지갑","재물운","오늘의 재물운","주의,절약,조심","오늘은 지출을 조심하고 절약하는 날이에요","money_today","money"),
            c("mt_004","Silver Rain","은빛 비","재물운","오늘의 재물운","예상치 못한,행운,풍요","예상치 못한 곳에서 재물 운이 내려올 수 있어요","money_today","money"),
            c("mt_005","Market Star","시장의 별","재물운","오늘의 재물운","거래,교환,활발","활발한 거래와 교환으로 재물이 움직이는 날이에요","money_today","money"),
            c("mt_006","Fortune Wheel","운명의 바퀴","재물운","오늘의 재물운","변화,순환,전환","재물 운이 전환점을 맞이하고 있어요","money_today","money"),

            // ── 재물운: 이번 달 금전운 ──
            c("mm_001","Harvest Moon","수확의 달","재물운","이번 달 금전운","결실,수확,보상","이번 달 노력의 결실이 재물로 돌아올 거예요","money_monthly","money"),
            c("mm_002","Tidal Wave","조류의 파도","재물운","이번 달 금전운","큰 변동,물결,흐름","이번 달 금전에 큰 물결이 일어날 수 있어요","money_monthly","money"),
            c("mm_003","Steady Stream","꾸준한 시냇물","재물운","이번 달 금전운","안정,꾸준함,지속","큰 변화는 없지만 꾸준한 재물의 흐름이 이어져요","money_monthly","money"),
            c("mm_004","Diamond Dust","다이아몬드 먼지","재물운","이번 달 금전운","가능성,숨겨진 가치,발견","숨겨진 재물 기회가 빛나고 있어요, 잘 찾아보세요","money_monthly","money"),
            c("mm_005","Red Ledger","붉은 장부","재물운","이번 달 금전운","조심,지출,관리","이번 달은 지출 관리에 특별히 신경 써야 해요","money_monthly","money"),
            c("mm_006","Gold Scales","황금 저울","재물운","이번 달 금전운","균형,공정,판단","수입과 지출의 균형을 잘 맞추는 달이 될 거예요","money_monthly","money"),

            // ── 재물운: 투자해도 될까? ──
            c("mi_001","Rising Phoenix","불사조의 부활","재물운","투자해도 될까?","기회,상승,성장","지금 투자하면 불사조처럼 상승할 기운이 있어요","money_invest","money"),
            c("mi_002","Frozen Asset","얼어붙은 자산","재물운","투자해도 될까?","동결,기다림,시기 부적절","지금은 투자보다 기다리는 것이 현명할 수 있어요","money_invest","money"),
            c("mi_003","Sharp Sword","예리한 검","재물운","투자해도 될까?","신중,분석,판단","날카로운 판단력으로 신중하게 결정하세요","money_invest","money"),
            c("mi_004","Hidden Gem","숨겨진 보석","재물운","투자해도 될까?","발견,기회,통찰","남들이 모르는 투자 기회가 숨어 있을 수 있어요","money_invest","money"),
            c("mi_005","Storm Warning","폭풍 경보","재물운","투자해도 될까?","위험,리스크,조심","투자에 폭풍이 올 수 있어요, 위험 관리가 중요해요","money_invest","money"),
            c("mi_006","Fertile Soil","비옥한 땅","재물운","투자해도 될까?","성장,씨앗,미래","지금 심은 투자의 씨앗이 풍요롭게 자랄 거예요","money_invest","money"),

            // ── 재물운: 취업/승진운 ──
            c("mj_001","Crown of Work","일의 왕관","재물운","취업/승진운","성취,인정,승진","당신의 노력이 드디어 인정받는 시기가 왔어요","money_job","money"),
            c("mj_002","Open Door","열린 문","재물운","취업/승진운","기회,새로운 시작,취업","새로운 기회의 문이 열리고 있어요, 도전해보세요","money_job","money"),
            c("mj_003","Rocky Path","험한 길","재물운","취업/승진운","어려움,인내,과정","지금은 힘들지만 꾸준히 나아가면 길이 보여요","money_job","money"),
            c("mj_004","Ladder Star","별빛 사다리","재물운","취업/승진운","상승,단계,성장","한 계단씩 별빛을 밟으며 위로 올라갈 때예요","money_job","money"),
            c("mj_005","Eagle Eye","독수리 눈","재물운","취업/승진운","통찰,기회 포착,예리함","독수리처럼 예리하게 기회를 포착하는 능력이 빛나요","money_job","money"),
            c("mj_006","Patient Seed","인내의 씨앗","재물운","취업/승진운","인내,준비,시간","지금은 씨앗을 뿌리는 시간, 때가 오면 꽃필 거예요","money_job","money"),

            // ── 건강운: 오늘의 건강운 ──
            c("ht_001","Vital Flame","생명의 불꽃","건강운","오늘의 건강운","활기,에너지,건강","오늘 생명력이 넘치는 활기찬 하루가 될 거예요","health_today","health"),
            c("ht_002","Gentle Rest","포근한 휴식","건강운","오늘의 건강운","휴식,회복,릴렉스","몸과 마음에 부드러운 휴식이 필요한 날이에요","health_today","health"),
            c("ht_003","Storm Cloud","먹구름","건강운","오늘의 건강운","주의,조심,몸 상태","오늘은 건강에 특별히 주의가 필요해요","health_today","health"),
            c("ht_004","Spring Water","샘물","건강운","오늘의 건강운","정화,상쾌함,청결","맑은 샘물처럼 몸이 정화되고 상쾌해지는 날이에요","health_today","health"),
            c("ht_005","Earth Root","땅의 뿌리","건강운","오늘의 건강운","안정,균형,기초","땅에 뿌리를 내린 듯 안정된 건강 상태예요","health_today","health"),
            c("ht_006","Moon Herb","달빛 약초","건강운","오늘의 건강운","치유,회복,돌봄","달빛 약초처럼 몸이 치유되는 기운이 흘러요","health_today","health"),

            // ── 건강운: 이번 주 컨디션 ──
            c("hw_001","Rising Energy","상승하는 기운","건강운","이번 주 컨디션","에너지 상승,활력,개선","이번 주 컨디션이 점점 좋아질 거예요","health_weekly","health"),
            c("hw_002","Tired Moon","피곤한 달","건강운","이번 주 컨디션","피로,쌓인 스트레스,충전 필요","이번 주는 충분한 휴식으로 피로를 풀어야 해요","health_weekly","health"),
            c("hw_003","Balance Scale","균형의 저울","건강운","이번 주 컨디션","균형,조화,안정","몸과 마음의 균형이 잘 맞는 한 주가 될 거예요","health_weekly","health"),
            c("hw_004","Green Burst","초록 폭발","건강운","이번 주 컨디션","폭발적 에너지,활기,넘침","초록빛 에너지가 폭발하는 활기찬 한 주예요","health_weekly","health"),
            c("hw_005","Caution Leaf","조심 잎사귀","건강운","이번 주 컨디션","주의,신중,예방","작은 신호를 무시하지 말고 미리 예방하세요","health_weekly","health"),
            c("hw_006","Healing Rain","치유의 비","건강운","이번 주 컨디션","치유,회복,씻어냄","비처럼 축적된 스트레스가 씻겨 내려가는 주예요","health_weekly","health"),

            // ── 건강운: 다이어트 성공할까? ──
            c("hd_001","Iron Will","철의 의지","건강운","다이어트 성공할까?","의지,결단,성공","강철 같은 의지로 다이어트에 성공할 기운이 넘쳐요","health_diet","health"),
            c("hd_002","Temptation","유혹의 사과","건강운","다이어트 성공할까?","유혹,흔들림,주의","맛있는 유혹이 기다리고 있어요, 의지력이 필요해요","health_diet","health"),
            c("hd_003","Slow Journey","느린 여정","건강운","다이어트 성공할까?","천천히,꾸준함,과정","빠른 변화보다 꾸준한 노력이 더 중요한 때예요","health_diet","health"),
            c("hd_004","Body Bloom","몸의 꽃","건강운","다이어트 성공할까?","변화,변신,아름다움","꽃이 피듯 아름다운 변화가 시작되고 있어요","health_diet","health"),
            c("hd_005","Plateau Moon","정체기의 달","건강운","다이어트 성공할까?","정체,인내,극복","지금은 정체기지만 이 고비를 넘기면 빛이 보여요","health_diet","health"),
            c("hd_006","Bright Mirror","빛나는 거울","건강운","다이어트 성공할까?","자기 사랑,긍정,자신감","거울에 비친 자신을 사랑하며 건강하게 나아가요","health_diet","health"),

            // ── 애정운: 지금 내 인연은? ──
            c("ad_001","Destiny Thread","운명의 실","애정운","지금 내 인연은?","운명,인연,이어짐","지금 당신 주변에 운명적 인연의 실이 감겨 있어요","affection_destiny","affection"),
            c("ad_002","Hidden Love","숨겨진 사랑","애정운","지금 내 인연은?","숨겨진,가까운 곳,발견","생각지 못한 가까운 곳에 인연이 있을 수 있어요","affection_destiny","affection"),
            c("ad_003","Distant Star","먼 별","애정운","지금 내 인연은?","거리,기다림,곧 만남","아직은 조금 멀리 있지만 곧 가까워질 인연이에요","affection_destiny","affection"),
            c("ad_004","Lotus Bond","연꽃의 인연","애정운","지금 내 인연은?","순수,아름다운 만남,연꽃","연꽃처럼 순수하고 아름다운 인연이 피어나고 있어요","affection_destiny","affection"),
            c("ad_005","Storm Before","嵐 전야","애정운","지금 내 인연은?","준비,곧 다가옴,예고","폭풍 전야처럼 설레는 인연이 곧 찾아올 거예요","affection_destiny","affection"),
            c("ad_006","Soul Mirror","영혼의 거울","애정운","지금 내 인연은?","자기 성장,먼저 나,준비","좋은 인연을 만나려면 먼저 자신을 사랑해야 해요","affection_destiny","affection"),

            // ── 애정운: 올해 결혼운 ──
            c("am_001","Wedding Star","결혼의 별","애정운","올해 결혼운","결혼,성사,좋은 기운","올해 결혼의 별이 환하게 빛나고 있어요","affection_marriage","affection"),
            c("am_002","Waiting Moon","기다리는 달","애정운","올해 결혼운","기다림,시간 필요,준비","지금은 준비하는 시간, 때가 되면 자연스럽게 이어져요","affection_marriage","affection"),
            c("am_003","Joined Rings","맞닿은 반지","애정운","올해 결혼운","연결,약속,완성","두 반지가 맞닿듯 인연이 완성되는 기운이 흘러요","affection_marriage","affection"),
            c("am_004","Rose Arch","장미 아치","애정운","올해 결혼운","아름다운 결실,축복,완성","장미 아치 아래 두 사람의 아름다운 결실이 기다려요","affection_marriage","affection"),
            c("am_005","Crosswind","교차하는 바람","애정운","올해 결혼운","변수,변화,유동적","바람처럼 변화가 많아 결혼운이 유동적인 시기예요","affection_marriage","affection"),
            c("am_006","New Chapter","새 장","애정운","올해 결혼운","새 시작,출발,변화","결혼이라는 새로운 장을 시작할 기운이 무르익었어요","affection_marriage","affection"),

            // ── 애정운: 소울메이트 찾기 ──
            c("as_001","Soul Echo","영혼의 울림","애정운","소울메이트 찾기","깊은 연결,공명,이해","영혼 깊이 울리는 특별한 연결이 다가오고 있어요","affection_soulmate","affection"),
            c("as_002","Mirror World","거울 세계","애정운","소울메이트 찾기","반영,나와 닮은,이해","나를 가장 잘 이해하는 소울메이트가 가까이 있어요","affection_soulmate","affection"),
            c("as_003","Cosmic Bond","우주의 연결","애정운","소울메이트 찾기","우주적,운명,초월","우주적 차원의 깊은 연결이 맺어질 기운이 있어요","affection_soulmate","affection"),
            c("as_004","Inner Light","내면의 빛","애정운","소울메이트 찾기","자기 발견,성장,준비","소울메이트를 만나기 전에 내면의 빛을 먼저 발견해요","affection_soulmate","affection"),
            c("as_005","Two Moons","두 개의 달","애정운","소울메이트 찾기","조화,함께,완전함","두 달이 어우러지듯 완벽한 조화를 이룰 인연이에요","affection_soulmate","affection"),
            c("as_006","North Star","북극성","애정운","소울메이트 찾기","방향,길잡이,확실함","북극성처럼 변하지 않는 특별한 인연이 기다려요","affection_soulmate","affection"),

            // ── 기타: 오늘의 종합운 ──
            c("ed_001","Full Moon","보름달","기타","오늘의 종합운","충만,완전,완성","보름달처럼 모든 것이 충만한 하루가 될 거예요","etc_daily","etc"),
            c("ed_002","New Moon","초승달","기타","오늘의 종합운","새 시작,가능성,출발","새로운 시작의 기운이 넘치는 하루예요","etc_daily","etc"),
            c("ed_003","Five Elements","오행의 조화","기타","오늘의 종합운","조화,균형,안정","모든 기운이 조화롭게 흐르는 평온한 하루예요","etc_daily","etc"),
            c("ed_004","Shooting Star","유성","기타","오늘의 종합운","행운,소원,기회","유성처럼 순간적이지만 빛나는 행운이 찾아와요","etc_daily","etc"),
            c("ed_005","Storm Eye","폭풍의 눈","기타","오늘의 종합운","고비,중심 잡기,집중","오늘은 중심을 잡고 흔들리지 않는 것이 중요해요","etc_daily","etc"),
            c("ed_006","Golden Hour","황금 시간","기타","오늘의 종합운","최적,지금,최고","지금 이 순간이 황금 시간, 최선을 다해보세요","etc_daily","etc"),

            // ── 기타: 이번 주 운세 ──
            c("ew_001","Rising Tide","밀려오는 조류","기타","이번 주 운세","상승,흐름,기세","이번 주 좋은 기세가 밀물처럼 밀려올 거예요","etc_weekly","etc"),
            c("ew_002","Quiet Lake","고요한 호수","기타","이번 주 운세","평온,안정,휴식","잔잔한 호수처럼 평온하고 안정적인 한 주예요","etc_weekly","etc"),
            c("ew_003","Lightning Week","번개의 주","기타","이번 주 운세","급변,돌발,예상 밖","예상치 못한 급변이 있을 수 있어요, 유연하게 대응하세요","etc_weekly","etc"),
            c("ew_004","Compass Star","나침반 별","기타","이번 주 운세","방향,결정,선택","이번 주 중요한 방향을 결정하는 순간이 올 거예요","etc_weekly","etc"),
            c("ew_005","Harvest Field","수확의 들판","기타","이번 주 운세","결실,보상,노력의 결과","그동안의 노력이 결실을 맺는 풍요로운 주예요","etc_weekly","etc"),
            c("ew_006","Gray Fog","회색 안개","기타","이번 주 운세","불명확,기다림,인내","아직은 안개 속이지만 이내 맑아질 거예요","etc_weekly","etc"),

            // ── 기타: 신년운 ──
            c("en_001","Dawn of Year","해의 여명","기타","신년운","새해,시작,희망","새해의 여명처럼 희망찬 한 해가 시작되고 있어요","etc_newyear","etc"),
            c("en_002","Year Cycle","해의 순환","기타","신년운","순환,변화,흐름","한 해의 순환 속에 당신에게 필요한 변화가 찾아와요","etc_newyear","etc"),
            c("en_003","Tiger Star","호랑이 별","기타","신년운","강인함,용기,도전","올해는 호랑이처럼 강인하게 도전하는 한 해예요","etc_newyear","etc"),
            c("en_004","Seed Year","씨앗의 해","기타","신년운","씨앗,준비,시작","올해 뿌린 씨앗이 내년에 꽃으로 피어날 거예요","etc_newyear","etc"),
            c("en_005","Crown Year","왕관의 해","기타","신년운","성취,정점,빛남","올해는 당신의 노력이 왕관처럼 빛나는 해예요","etc_newyear","etc"),
            c("en_006","Phoenix Year","불사조의 해","기타","신년운","재탄생,변환,극적 변화","불사조처럼 새롭게 태어나는 극적인 한 해예요","etc_newyear","etc"),

            // ── 기타: 학업/시험운 ──
            c("es_001","Scholar Star","학자의 별","기타","학업/시험운","학문,집중,성취","학자의 별이 빛나는 날, 공부가 잘 되는 날이에요","etc_study","etc"),
            c("es_002","Empty Page","빈 페이지","기타","학업/시험운","준비,시작 전,기초","아직 빈 페이지, 꾸준히 채워나가는 것이 중요해요","etc_study","etc"),
            c("es_003","Exam Moon","시험의 달","기타","학업/시험운","집중,실력 발휘,자신감","달빛이 응원하는 시험 날, 실력을 마음껏 펼치세요","etc_study","etc"),
            c("es_004","Wise Owl","현명한 올빼미","기타","학업/시험운","지혜,통찰,이해","올빼미처럼 깊이 이해하며 공부하는 것이 열쇠예요","etc_study","etc"),
            c("es_005","Study Storm","공부 폭풍","기타","학업/시험운","열정,몰입,집중","폭풍처럼 공부에 몰입하는 에너지가 넘쳐나요","etc_study","etc"),
            c("es_006","Lucky Pen","행운의 펜","기타","학업/시험운","행운,실력+운,최선","실력과 운이 만나는 행운의 순간이 찾아와요","etc_study","etc"),

            // ── 기타: 여행운 ──
            c("etr_001","Adventure Call","모험의 부름","기타","여행운","모험,설렘,새로운 곳","모험이 당신을 부르고 있어요, 떠날 준비를 해보세요","etc_travel","etc"),
            c("etr_002","Safe Harbor","안전한 항구","기타","여행운","안전,편안,좋은 여행","안전하고 편안한 여행이 기다리고 있어요","etc_travel","etc"),
            c("etr_003","Road Mist","길의 안개","기타","여행운","계획 변경,예상 밖,유연함","여행 중 예상치 못한 변화가 있을 수 있어요","etc_travel","etc"),
            c("etr_004","Ocean Moon","바다의 달","기타","여행운","낭만,치유,해방","바다 위 달빛처럼 여행이 당신을 치유해줄 거예요","etc_travel","etc"),
            c("etr_005","Mountain Peak","산의 정상","기타","여행운","도전,성취,정복","도전적인 여행이 당신에게 큰 성취감을 줄 거예요","etc_travel","etc"),
            c("etr_006","New Road","새로운 길","기타","여행운","발견,새로운 경험,확장","이 여행에서 새로운 자신을 발견하게 될 거예요","etc_travel","etc"),

            // ── 기타: 대인관계운 ──
            c("er_001","Social Star","사교의 별","기타","대인관계운","인기,좋은 관계,활발","주변 사람들과 활발하고 좋은 관계가 이어질 거예요","etc_relationship","etc"),
            c("er_002","Bridge Card","다리 카드","기타","대인관계운","화해,연결,소통","갈등이 있다면 다리처럼 연결하며 화해할 수 있어요","etc_relationship","etc"),
            c("er_003","Fence Star","울타리 별","기타","대인관계운","경계,보호,선 긋기","필요하다면 적절한 경계를 설정하는 것이 중요해요","etc_relationship","etc"),
            c("er_004","Mirror People","거울 사람들","기타","대인관계운","반영,나의 반영,자기 이해","주변 사람들은 나를 비추는 거울이에요, 잘 바라봐요","etc_relationship","etc"),
            c("er_005","Group Moon","집단의 달","기타","대인관계운","공동체,협력,함께","함께할 때 더 빛나는 달처럼 협력이 열쇠예요","etc_relationship","etc"),
            c("er_006","Lone Star","고독한 별","기타","대인관계운","혼자만의 시간,성찰,재정비","잠시 혼자만의 시간을 갖는 것이 관계를 더 좋게 해요","etc_relationship","etc")
        ));
    }

    private TarotCard c(String id, String nameEn, String nameKr, String category, String subcategory,
                         String keywords, String description, String fortuneCategory, String colorTheme) {
        return TarotCard.builder()
                .id(id).nameEn(nameEn).nameKr(nameKr).category(category).subcategory(subcategory)
                .keywords(keywords).description(description).fortuneCategory(fortuneCategory).colorTheme(colorTheme)
                .build();
    }
}
