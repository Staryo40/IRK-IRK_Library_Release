import json
import re
from urllib.parse import urljoin

from bs4 import BeautifulSoup
import requests


class MataKuliahIRK:
    def __init__(self, title, link):
        self.title = title
        self.link = link
        self.years = []
    
    def add_matkul_year(self, year):
        self.years.append(year)

    def to_dict(self):
        return {
            "title": self.title,
            "link": self.link,
            "years": [y.to_dict() for y in self.years]
        }


class MataKuliahYear:
    def __init__(self, title, link):
        self.title = title
        self.link = link
        self.slides = []

    def add_slides(self, slide):
        self.slides.append(slide)
    
    def to_dict(self):
        return {
            "title": self.title,
            "link": self.link,
            "slides": [s.to_dict() for s in self.slides]
        }
    
    def clean_slides(self):
        for i in range(len(self.slides) - 2, -1, -1):
            curr_title = self.slides[i].title
            next_title = self.slides[i + 1].title

            match_index = curr_title.find(next_title)
            if match_index != -1:
                self.slides[i].title = curr_title[:match_index].strip()

class MataKuliahSlide:
    def __init__(self, title, link):
        self.title = title
        self.link = link
    
    def to_dict(self):
        return {
            "title": self.title,
            "link": self.link
        }

def scrape_matakuliah(base_link, matkul_list, year_amount=-1):
    result = []

    for matkul_path in matkul_list:
        full_link = urljoin(base_link, matkul_path)
        matkul_title = matkul_path.split("/")[0] 
        matkul_obj = MataKuliahIRK(matkul_title, full_link)

        print(f"Scraping MataKuliah: {matkul_title} ({full_link})")
        r = requests.get(full_link)
        soup = BeautifulSoup(r.text, "html.parser")

        # --- find candidate year links (preserve page order) ---
        year_links = []
        for a in soup.find_all("a", href=True):
            b = a.find("b")
            text_b = b.get_text(strip=True) if b else ""
            href = a["href"]

            # Heuristics: prefer <a><b> that contains Semester/Tahun,
            # or an href that contains a YYYY-YYYY pattern.
            if b and ("Semester" in text_b or "Tahun" in text_b):
                year_links.append((text_b, urljoin(full_link, href)))
            else:
                if re.search(r"\d{4}[-/]\d{4}", href):
                    year_links.append((a.get_text(" ", strip=True), urljoin(full_link, href)))

        # print(f"{matkul_title} years: {year_links}")

        # Deduplicate while preserving order
        seen = set()
        uniq_year_links = []
        for t, l in year_links:
            if l not in seen:
                seen.add(l)
                uniq_year_links.append((t, l))

        # print(f"{matkul_title} uniq years: {uniq_year_links}")

        if year_amount != -1:
            uniq_year_links = uniq_year_links[:year_amount]

        for year_title, year_link in uniq_year_links:
            year_obj = MataKuliahYear(year_title, year_link)

            print(f"  Scraping Year: {year_title} ({year_link})")
            r_year = requests.get(year_link)
            soup_year = BeautifulSoup(r_year.text, "html.parser")

            slide_anchor = soup_year.find("a", attrs={"name": "SlideKuliah"})
            if slide_anchor:
                ol_tag = slide_anchor.find_next("ol")
                if ol_tag:
                    for li in ol_tag.find_all("li"):
                        a_slide = None
                        for a in li.find_all("a", href=True):
                            if a.get_text(strip=True):
                                a_slide = a
                                break

                        if a_slide:
                            full_slide_title = a_slide.get_text(strip=True)
                            slide_link = urljoin(year_link.rsplit("/", 1)[0] + "/", a_slide["href"])
                            slide_obj = MataKuliahSlide(full_slide_title, slide_link)
                            year_obj.add_slides(slide_obj)

            year_obj.clean_slides()
            matkul_obj.add_matkul_year(year_obj)

        result.append(matkul_obj)

    return result

def export_to_json(matkul_list, filename):
    data = [m.to_dict() for m in matkul_list]
    with open(filename, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=4, ensure_ascii=False)

# Example usage:
if __name__ == "__main__":
    base_link = "https://informatika.stei.itb.ac.id/~rinaldi.munir/"
    matkul_list = [
        "Matdis/matdis.htm",
        "AljabarGeometri/algeo.htm",
        "Stmik/stmik.htm"
    ]
    scraped_data = scrape_matakuliah(base_link, matkul_list, year_amount=2)
    export_to_json(scraped_data, "matkul.json")