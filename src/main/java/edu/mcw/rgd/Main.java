package edu.mcw.rgd;

import edu.mcw.rgd.process.MemoryMonitor;
import edu.mcw.rgd.process.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.core.io.FileSystemResource;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author mtutaj
 * @since Dec 12, 2017
 */
public class Main {

    Logger log = LogManager.getLogger("status");

    private String version;

    public static void main(String[] args) throws Exception {

        DefaultListableBeanFactory bf = new DefaultListableBeanFactory();
        new XmlBeanDefinitionReader(bf).loadBeanDefinitions(new FileSystemResource("properties/AppConfigure.xml"));

        Main loader = (Main) (bf.getBean("main"));

        Strain2AlleleAnnotator strainAnnotator = (Strain2AlleleAnnotator) (bf.getBean("strainAnnotator"));
        Allele2GeneAnnotator alleleAnnotator = (Allele2GeneAnnotator) (bf.getBean("alleleAnnotator"));

        long time0 = System.currentTimeMillis();
        try {
            loader.run(strainAnnotator, alleleAnnotator);
        } catch (Exception e) {
            Utils.printStackTrace(e, loader.log);
            loader.log.info("=== FAILED === elapsed time: " + Utils.formatElapsedTime(time0, System.currentTimeMillis()));
            throw e;
        }
    }
    
    void run(BaseAnnotator strainAnnotator, BaseAnnotator alleleAnnotator) throws Exception {

        Date dateStart = new Date();

        MemoryMonitor memoryMonitor = new MemoryMonitor();
        memoryMonitor.start();

        log.info(getVersion());

        SimpleDateFormat sdt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        log.info("  started at: "+sdt.format(dateStart));
        log.info("  "+strainAnnotator.getDao().getConnectionInfo());
        log.info("===");

        // create mutant-strain TO allele TO gene TO orthologous genes annotations
        strainAnnotator.run();

        // create mutant-allele TO gene TO orthologous genes annotations
        alleleAnnotator.run();

        memoryMonitor.stop();
        log.info(memoryMonitor.getSummary());
        log.info("=== OK === elapsed time: " + Utils.formatElapsedTime(dateStart.getTime(), System.currentTimeMillis()));
        log.info("");
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getVersion() {
        return version;
    }
}

