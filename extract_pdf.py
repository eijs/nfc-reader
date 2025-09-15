import PyPDF2
import sys

def extract_pdf_text(pdf_path):
    try:
        with open(pdf_path, 'rb') as file:
            reader = PyPDF2.PdfReader(file)
            text = ""
            for page_num, page in enumerate(reader.pages):
                page_text = page.extract_text()
                text += f"\n=== 第 {page_num + 1} 页 ===\n"
                text += page_text + "\n"
            return text
    except Exception as e:
        return f"提取PDF文本时出错: {str(e)}"

if __name__ == "__main__":
    pdf_path = r"c:\Users\Redmi\Desktop\nfc\医废芯片箱包技术文档.pdf"
    extracted_text = extract_pdf_text(pdf_path)
    
    # 保存到文件，使用UTF-8编码
    with open(r"c:\Users\Redmi\Desktop\nfc\医废芯片箱包技术文档_可读版本.txt", 'w', encoding='utf-8') as f:
        f.write(extracted_text)
    
    print("PDF文本已成功提取并保存到: 医废芯片箱包技术文档_可读版本.txt")
    print("\n=== 文档内容预览 ===\n")
    print(extracted_text[:1000] + "..." if len(extracted_text) > 1000 else extracted_text)