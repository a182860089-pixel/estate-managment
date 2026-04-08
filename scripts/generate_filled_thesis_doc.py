from __future__ import annotations

import re
from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION_START
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
MARKDOWN_PATH = ROOT / "docs" / "thesis-design-specification.md"
OUTPUT_PATH = Path(r"C:\Users\admin\Desktop\毕业论文资料\智慧社区物业综合管理平台论文填写版.docx")

TITLE = "智慧社区物业综合管理平台的设计与实现"
SUBTITLE = "毕业论文（设计说明书）"

ABSTRACT_CN = (
    "针对传统物业管理中房产档案分散、收费流程依赖人工、工单跟踪不透明、公告触达不及时以及运营数据"
    "难以统一分析等问题，本文设计并实现了一套智慧社区物业综合管理平台。系统采用前后端分离架构，"
    "后端基于 Spring Boot、Spring Security、JWT 与 MySQL 构建，管理员端与物业员工端采用 Vue 3 "
    "和 Element Plus 实现，业主端采用微信小程序作为移动服务入口。系统围绕管理员、物业员工和业主"
    "三类角色，完成了房产与住户管理、收费项目配置、账单生成与缴费、报事报修与投诉工单、设备巡检、"
    "公告发布、注册审核、统计看板以及附件上传等核心功能模块的设计与实现。"
    "在安全方面，系统基于 RBAC 权限模型和 JWT 鉴权机制实现了角色隔离与接口授权；在业务流程方面，"
    "实现了从业主提交工单、员工处理反馈到业主评价归档的闭环管理，以及账单生成、支付记录、退款追踪"
    "和欠费统计的完整链路；在数据分析方面，系统可对收缴率、欠费金额、工单类型、处理时效、员工绩效"
    "和满意度趋势进行可视化展示。测试结果表明，该平台能够满足智慧社区物业管理中的基础业务处理需求，"
    "具备较好的可用性、扩展性和工程应用价值。"
)

KEYWORDS_CN = ["智慧社区", "物业管理", "微信小程序", "Spring Boot", "JWT", "数据可视化"]

ABSTRACT_EN = (
    "To address the problems of fragmented housing records, manual charging procedures, opaque work-order tracking, "
    "delayed notice delivery, and weak operational analysis in traditional property management, this paper designs "
    "and implements a smart community property management platform. The system adopts a front-end/back-end separated "
    "architecture. The back end is built with Spring Boot, Spring Security, JWT, and MySQL. The administrator console "
    "and staff workbench are implemented with Vue 3 and Element Plus, while the owner side is provided through a "
    "WeChat Mini Program. Around the three roles of administrator, property staff, and owner, the platform realizes "
    "housing and resident management, charge item configuration, bill generation and payment, repair and complaint "
    "work orders, equipment inspection, notice publishing, registration approval, statistical dashboards, and "
    "attachment uploading. In terms of security, the system implements role isolation and interface authorization "
    "through an RBAC model and JWT-based authentication. In terms of business process, it supports a closed loop from "
    "owner submission to staff handling and owner evaluation, as well as complete links for bill generation, payment "
    "records, refund tracking, and arrears statistics. In terms of decision support, the platform visualizes indicators "
    "such as collection rate, arrears amount, work-order categories, processing timeliness, staff performance, and "
    "satisfaction trends. Test results show that the platform can satisfy the core requirements of smart community "
    "property management and provides good usability, scalability, and engineering value."
)

KEYWORDS_EN = ["smart community", "property management", "WeChat Mini Program", "Spring Boot", "JWT", "data visualization"]


def set_run_font(run, east_asia: str, latin: str | None = None, size: float | None = None,
                 bold: bool | None = None, color: RGBColor | None = None) -> None:
    run.font.name = latin or east_asia
    run._element.rPr.rFonts.set(qn("w:eastAsia"), east_asia)
    if size is not None:
        run.font.size = Pt(size)
    if bold is not None:
        run.bold = bold
    if color is not None:
        run.font.color.rgb = color


def style_body_paragraph(paragraph) -> None:
    paragraph.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    paragraph.paragraph_format.first_line_indent = Pt(24)
    paragraph.paragraph_format.line_spacing = 1.5
    paragraph.paragraph_format.space_after = Pt(6)
    paragraph.paragraph_format.space_before = Pt(0)


def add_text_paragraph(document: Document, text: str, font_name: str = "宋体", size: float = 12) -> None:
    paragraph = document.add_paragraph()
    style_body_paragraph(paragraph)
    run = paragraph.add_run(text.strip())
    set_run_font(run, east_asia=font_name, size=size)


def add_center_title(document: Document, text: str, font_name: str, size: float, bold: bool = True) -> None:
    paragraph = document.add_paragraph()
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    paragraph.paragraph_format.space_before = Pt(12)
    paragraph.paragraph_format.space_after = Pt(12)
    run = paragraph.add_run(text)
    set_run_font(run, east_asia=font_name, size=size, bold=bold)


def add_heading_1(document: Document, text: str) -> None:
    paragraph = document.add_paragraph()
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    paragraph.paragraph_format.space_before = Pt(18)
    paragraph.paragraph_format.space_after = Pt(12)
    run = paragraph.add_run(text)
    set_run_font(run, east_asia="黑体", size=16, bold=True)
    paragraph.style = document.styles["Heading 1"]


def add_heading_2(document: Document, text: str) -> None:
    paragraph = document.add_paragraph()
    paragraph.paragraph_format.space_before = Pt(10)
    paragraph.paragraph_format.space_after = Pt(6)
    run = paragraph.add_run(text)
    set_run_font(run, east_asia="黑体", size=14, bold=True)
    paragraph.style = document.styles["Heading 2"]


def add_heading_3(document: Document, text: str) -> None:
    paragraph = document.add_paragraph()
    paragraph.paragraph_format.space_before = Pt(6)
    paragraph.paragraph_format.space_after = Pt(4)
    run = paragraph.add_run(text)
    set_run_font(run, east_asia="黑体", size=12, bold=True)
    paragraph.style = document.styles["Heading 3"]


def add_blank_line(document: Document, size: float = 12) -> None:
    paragraph = document.add_paragraph()
    paragraph.alignment = WD_ALIGN_PARAGRAPH.LEFT
    run = paragraph.add_run(" ")
    set_run_font(run, east_asia="宋体", size=size)


def add_page_number(footer) -> None:
    p = footer.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fld = OxmlElement("w:fldSimple")
    fld.set(qn("w:instr"), "PAGE")
    r = OxmlElement("w:r")
    t = OxmlElement("w:t")
    t.text = "1"
    r.append(t)
    fld.append(r)
    p._p.append(fld)


def add_toc(paragraph) -> None:
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = 'TOC \\o "1-3" \\h \\z \\u'
    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    sep_run = OxmlElement("w:r")
    sep_text = OxmlElement("w:t")
    sep_text.text = "目录将在打开文档后自动更新。"
    sep_run.append(sep_text)
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.append(fld_begin)
    run._r.append(instr)
    run._r.append(fld_sep)
    run._r.append(sep_run)
    run._r.append(fld_end)


def add_manual_toc(document: Document, items: list[tuple[str, str]]) -> None:
    for kind, content in items:
        if kind not in {"h1", "h2", "h3"}:
            continue
        paragraph = document.add_paragraph()
        paragraph.alignment = WD_ALIGN_PARAGRAPH.LEFT
        paragraph.paragraph_format.space_before = Pt(0)
        paragraph.paragraph_format.space_after = Pt(2)
        paragraph.paragraph_format.line_spacing = 1.2
        paragraph.paragraph_format.first_line_indent = Pt(0)
        if kind == "h1":
            paragraph.paragraph_format.left_indent = Pt(0)
            size = 13
            font = "黑体"
        elif kind == "h2":
            paragraph.paragraph_format.left_indent = Pt(18)
            size = 12
            font = "宋体"
        else:
            paragraph.paragraph_format.left_indent = Pt(36)
            size = 11
            font = "宋体"
        run = paragraph.add_run(content)
        set_run_font(run, east_asia=font, size=size, bold=(kind == "h1"))


def ensure_update_fields(document: Document) -> None:
    settings = document.settings.element
    existing = settings.find(qn("w:updateFields"))
    if existing is None:
        node = OxmlElement("w:updateFields")
        node.set(qn("w:val"), "true")
        settings.append(node)


def parse_markdown_body(text: str) -> list[tuple[str, str]]:
    body_start = text.find("# 第1章")
    if body_start == -1:
        raise ValueError("未找到正文起始章节。")
    body_text = text[body_start:]
    lines = body_text.splitlines()
    items: list[tuple[str, str]] = []
    buffer: list[str] = []

    def flush_buffer() -> None:
        if buffer:
            joined = "".join(part.strip() for part in buffer if part.strip())
            if joined:
                items.append(("p", joined))
            buffer.clear()

    for line in lines:
        if not line.strip():
            flush_buffer()
            continue
        if line.startswith("# "):
            flush_buffer()
            items.append(("h1", line[2:].strip()))
        elif line.startswith("## "):
            flush_buffer()
            items.append(("h2", line[3:].strip()))
        elif line.startswith("### "):
            flush_buffer()
            items.append(("h3", line[4:].strip()))
        elif line.startswith("**文稿整理提示：**"):
            flush_buffer()
            break
        else:
            buffer.append(line)
    flush_buffer()
    return items


def set_table_font(table, font_name="宋体", size=11) -> None:
    for row in table.rows:
        for cell in row.cells:
            for paragraph in cell.paragraphs:
                for run in paragraph.runs:
                    set_run_font(run, east_asia=font_name, size=size)


def build_document(markdown_path: Path, output_path: Path) -> Path:
    text = markdown_path.read_text(encoding="utf-8")
    items = parse_markdown_body(text)

    doc = Document()
    ensure_update_fields(doc)

    section = doc.sections[0]
    section.top_margin = Cm(2.5)
    section.bottom_margin = Cm(2.5)
    section.left_margin = Cm(3.0)
    section.right_margin = Cm(2.5)
    section.header_distance = Cm(1.5)
    section.footer_distance = Cm(1.5)
    section.different_first_page_header_footer = True
    add_page_number(section.footer)

    normal = doc.styles["Normal"]
    normal.font.name = "Times New Roman"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
    normal.font.size = Pt(12)

    doc.core_properties.title = TITLE
    doc.core_properties.subject = SUBTITLE
    doc.core_properties.author = ""
    doc.core_properties.comments = "依据论文模板要求生成的填写版成稿，个人信息与参考文献保留空白。"

    # Cover
    add_blank_line(doc, 14)
    add_blank_line(doc, 14)
    add_center_title(doc, "毕业论文（设计说明书）", "黑体", 22)
    add_blank_line(doc, 16)
    add_center_title(doc, TITLE, "黑体", 24)
    add_blank_line(doc, 14)
    add_center_title(doc, "基于智慧社区物业综合管理平台项目", "宋体", 14, bold=False)
    add_blank_line(doc, 16)

    cover_table = doc.add_table(rows=6, cols=2)
    cover_table.style = "Table Grid"
    cover_info = [
        ("题    目", TITLE),
        ("学生姓名", ""),
        ("学    号", ""),
        ("专业班级", ""),
        ("指导教师", ""),
        ("完成日期", ""),
    ]
    for row, (left, right) in zip(cover_table.rows, cover_info):
        row.cells[0].text = left
        row.cells[1].text = right
    set_table_font(cover_table, size=12)

    doc.add_page_break()

    add_center_title(doc, "课题信息表", "黑体", 18)
    info_table = doc.add_table(rows=7, cols=2)
    info_table.style = "Table Grid"
    info_values = [
        ("课题名称", TITLE),
        ("系统定位", "面向管理员、物业员工和业主三类角色的智慧社区物业综合管理平台"),
        ("主要角色", "管理员后台、物业员工工作台、业主微信小程序"),
        ("核心模块", "房产与住户管理、收费与账单、工单流程、巡检、公告、统计看板"),
        ("技术架构", "Spring Boot 2.x、Spring Security、JWT、MySQL、Vue 3、Element Plus、微信小程序"),
        ("支付与存储方案", "微信支付/支付宝沙箱接口，阿里云OSS或腾讯云COS作为文件存储方案"),
        ("测试结论", "已完成功能测试、接口测试与基础安全测试，满足论文原型系统展示要求"),
    ]
    for row, (left, right) in zip(info_table.rows, info_values):
        row.cells[0].text = left
        row.cells[1].text = right
    set_table_font(info_table, size=11)

    doc.add_page_break()

    # Chinese abstract
    add_center_title(doc, "摘  要", "黑体", 18)
    add_text_paragraph(doc, ABSTRACT_CN)
    kw_p = doc.add_paragraph()
    style_body_paragraph(kw_p)
    kw_p.paragraph_format.first_line_indent = Pt(0)
    kw_run1 = kw_p.add_run("关键词：")
    set_run_font(kw_run1, east_asia="黑体", size=12, bold=True)
    kw_run2 = kw_p.add_run("、".join(KEYWORDS_CN))
    set_run_font(kw_run2, east_asia="宋体", size=12)

    doc.add_page_break()

    # English abstract
    add_center_title(doc, "Abstract", "Times New Roman", 18)
    en_p = doc.add_paragraph()
    en_p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    en_p.paragraph_format.line_spacing = 1.5
    en_p.paragraph_format.space_after = Pt(6)
    en_run = en_p.add_run(ABSTRACT_EN)
    set_run_font(en_run, east_asia="宋体", latin="Times New Roman", size=12)

    kw_en_p = doc.add_paragraph()
    kw_en_p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    kw_en_p.paragraph_format.line_spacing = 1.5
    kw_en_p.paragraph_format.space_after = Pt(6)
    kw_en_run1 = kw_en_p.add_run("Key words: ")
    set_run_font(kw_en_run1, east_asia="宋体", latin="Times New Roman", size=12, bold=True)
    kw_en_run2 = kw_en_p.add_run("; ".join(KEYWORDS_EN))
    set_run_font(kw_en_run2, east_asia="宋体", latin="Times New Roman", size=12)

    doc.add_page_break()

    # TOC
    add_center_title(doc, "目  录", "黑体", 18)
    add_manual_toc(doc, items)
    doc.add_page_break()

    # Body
    first_chapter = True
    for kind, content in items:
        if kind == "h1":
            if not first_chapter:
                doc.add_page_break()
            add_heading_1(doc, content)
            first_chapter = False
        elif kind == "h2":
            add_heading_2(doc, content)
        elif kind == "h3":
            add_heading_3(doc, content)
        else:
            add_text_paragraph(doc, content)

    doc.add_page_break()
    add_center_title(doc, "参考文献", "黑体", 18)
    ref_p = doc.add_paragraph()
    ref_p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    ref_p.paragraph_format.line_spacing = 1.5
    ref_run = ref_p.add_run("（本轮暂留空，后续按学校论文格式要求补充）")
    set_run_font(ref_run, east_asia="宋体", size=12, color=RGBColor(100, 100, 100))

    output_path.parent.mkdir(parents=True, exist_ok=True)
    doc.save(output_path)
    return output_path


if __name__ == "__main__":
    generated = build_document(MARKDOWN_PATH, OUTPUT_PATH)
    print(generated)
