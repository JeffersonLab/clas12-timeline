package org.jlab.clas.timeline.histograms;

import org.jlab.clas.timeline.util.RunDependentCut;

import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;

import org.jlab.detector.qadb.QadbBinSequence;
import org.jlab.clas.timeline.histograms.qadb.QadbBinHistograms;

import org.jlab.io.base.DataEvent;
import org.jlab.io.hipo.HipoDataSource;
import org.jlab.groot.base.GStyle;
import org.jlab.groot.data.TDirectory;

public class run_histograms {

  public run_histograms(){}

  public static void main(String[] args) {
    System.setProperty("java.awt.headless", "true");
    GStyle.setPalette("kRainBow");
    int count = 0;
    int runNum = 0;
    String outputDir = "plots";
    String filelist = "list_of_files.txt";
    String whichHistos = "all";
    final float EB = args.length>4 ? Float.parseFloat(args[4]) : 10.2f;
    boolean useTB=true;
    if(args.length>0)runNum=Integer.parseInt(args[0]);
    if(args.length>1)outputDir=args[1];
    if(args.length>2)filelist=args[2];
    if(args.length>3)whichHistos=args[3];
    if(args.length>5)if(Integer.parseInt(args[5])==0)useTB=false;
    System.out.println("will process run number "+runNum+" from list "+filelist+", beam energy setting "+EB);

    // get the dataset which contains this run number
    var dataset = RunDependentCut.findDataset(runNum);

    // handle `whichHistos`, to decide which histograms to activate
    final boolean enableHistosQadb, enableHistosDet, enableHistosTrig;
    switch(whichHistos) {
      case "all"  -> { enableHistosQadb = true;  enableHistosDet = true;  enableHistosTrig = true;  }
      case "qadb" -> { enableHistosQadb = true;  enableHistosDet = false; enableHistosTrig = false; }
      case "det"  -> { enableHistosQadb = false; enableHistosDet = true;  enableHistosTrig = true;  }
      case "trig" -> { enableHistosQadb = false; enableHistosDet = false; enableHistosTrig = true;  }
      default     -> throw new RuntimeException("unknown 'whichHistos' setting '" + whichHistos + "'");
    }

    // get list of input HIPO files
    List<String> input_file_list = new ArrayList<String>();
    File file = new File(filelist);
    Scanner read;
    try {
      read = new Scanner(file);
      do {
        String filename = read.next()
          .replaceAll("^file:", "")
          .replaceAll("^mss:", "");
        if(runNum==0 || filename.contains(String.format("%d",runNum) ) ){
          input_file_list.add(filename);
          System.out.println("adding "+filename);
        }

      }while (read.hasNext());
      read.close();
    }catch(IOException e){
      e.printStackTrace();
      System.exit(100);
    }
    int progresscount = 0;
    int filetot = input_file_list.size();
    long startTime = System.currentTimeMillis();
    long previousTime = System.currentTimeMillis();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");

    // declare histogramming classes
    QadbBinSequence<QadbBinHistograms> qa_seq = null;
    GeneralMon ana_mon      = null;
    DCandFTOF  ana_dc_ftof  = null;
    CTOF       ana_ctof     = null;
    HTCC       ana_htcc     = null;
    LTCC       ana_ltcc     = null;
    RICH       ana_rich     = null;
    CND        ana_cnd      = null;
    CVT        ana_cvt      = null;
    FT         ana_ft       = null;
    BAND       ana_band     = null;
    ALERT      ana_alert    = null;
    Helicity   ana_helicity = null;
    Trigger    ana_trigger  = null;

    // instantiate histogramming classes
    if(enableHistosQadb) {
      try {
        qa_seq = new QadbBinSequence<>(
            input_file_list,
            2000,
            (bin_num) -> new QadbBinHistograms(bin_num, EB));
      }
      catch (RuntimeException e) {
        System.err.println("WARNING: Failed to construct QadbBinSequence; reason: " + e.getMessage());
      }
    }
    if(enableHistosDet) {
      ana_mon      = new GeneralMon(runNum,outputDir,EB,useTB);
      ana_dc_ftof  = new DCandFTOF(runNum,outputDir,useTB);
      ana_ctof     = new CTOF(runNum,outputDir,useTB);
      ana_htcc     = new HTCC(runNum,outputDir);
      ana_ltcc     = new LTCC(runNum,outputDir,EB,useTB);
      ana_rich     = new RICH(runNum,outputDir,EB,useTB);
      ana_cnd      = new CND(runNum,outputDir,useTB);
      ana_cvt      = dataset != "rgl" ? new CVT() : null;
      ana_ft       = new FT(runNum,outputDir,useTB);
      ana_band     = new BAND(runNum,outputDir,EB,useTB);
      ana_alert    = dataset == "rgl" ? new ALERT(runNum,outputDir,EB,useTB) : null;
      ana_helicity = new Helicity();
    }
    if(enableHistosTrig) {
      ana_trigger = new Trigger();
    }

    // fill QADB charge histograms
    if(qa_seq != null) {
      for(var qa_bin : qa_seq) {
        qa_bin.data.charge.fillDSC2(qa_bin);
      }
    }

    // loop over input HIPO files
    for (String input_file : input_file_list) {
      progresscount++;
      System.out.println(String.format(">>>>>>>>>>>>>>>> %s",input_file));
      File varTmpDir = new File(input_file);
      if(!varTmpDir.exists()) {
        System.err.println(String.format("ERROR: FILE DOES NOT EXIST: '%s'",input_file));
        continue;
      }
      System.out.println("READING NOW "+input_file);
      HipoDataSource reader = new HipoDataSource();
      reader.open(input_file);
      while(reader.hasEvent()) {
        DataEvent event = reader.getNextEvent();

        // call each histogramming class instance's `processEvent`
        if(ana_mon!=null) ana_mon.processEvent(event);
        if(ana_ctof!=null) ana_ctof.processEvent(event);
        if(ana_dc_ftof!=null) ana_dc_ftof.processEvent(event);
        if(ana_htcc!=null) ana_htcc.processEvent(event);
        if(ana_ltcc!=null) ana_ltcc.processEvent(event);
        if(ana_cnd!=null) ana_cnd.processEvent(event);
        if(ana_cvt!=null) ana_cvt.processEvent(event);
        if(ana_ft!=null) ana_ft.processEvent(event);
        if(ana_band!=null) ana_band.processEvent(event);
        if(ana_alert!=null) ana_alert.processEvent(event);
        if(ana_rich!=null) ana_rich.processEvent(event);
        if(ana_helicity!=null) ana_helicity.processEvent(event);
        if(ana_trigger!=null) ana_trigger.processEvent(event);

        // call the QA bin's histogramming `processEvent`
        if(qa_seq!=null) {
          if(event.hasBank("RUN::config")) {
            var cfg_bank = event.getBank("RUN::config");
            if(cfg_bank.rows() > 0) {
              var qa_bin_opt = qa_seq.findBin(cfg_bank.getLong("timestamp", 0));
              if(qa_bin_opt.isPresent()) {
                qa_bin_opt.get().data.processEvent(event);
              }
            }
          }
        }

        count++;
        if(count%100000 == 0){
          long nowTime = System.currentTimeMillis();
          long elapsedTime = nowTime - previousTime;
          long totalTime = nowTime - startTime;
          elapsedTime = elapsedTime/1000;
          totalTime = totalTime/1000;
          Date date = new Date();
          System.out.println(count/1000 + "k events (this is all analysis on "+input_file+") ; time : " + dateFormat.format(date) + " , last elapsed : " + elapsedTime + "s ; total elapsed : " + totalTime + "s ; progress : "+progresscount+"/"+filetot);
          previousTime = nowTime;
        }
      }
      reader.close();
    }
    System.out.println("Total : " + count + " events");

    // call each histogramming class instance's `write`
    if(ana_mon!=null) ana_mon.write();
    if(ana_ctof!=null) ana_ctof.write();
    if(ana_dc_ftof!=null) ana_dc_ftof.write();
    if(ana_htcc!=null) ana_htcc.write();
    if(ana_ltcc!=null) ana_ltcc.write();
    if(ana_cnd!=null) ana_cnd.write();
    if(ana_cvt!=null) ana_cvt.write(outputDir, runNum);
    if(ana_ft!=null) ana_ft.write();
    if(ana_band!=null) ana_band.write();
    if(ana_alert!=null) ana_alert.write();
    if(ana_rich!=null) ana_rich.write();
    if(ana_helicity!=null) ana_helicity.write(outputDir, runNum);
    if(ana_trigger!=null) ana_trigger.write(outputDir, runNum);

    // write QADB histograms and binning specification files
    if(qa_seq!=null) {
      TDirectory qa_tdir = new TDirectory();
      qa_tdir.mkdir("/QADB/");
      for(var qa_bin : qa_seq) {
        qa_bin.data.write(qa_tdir);
      }
      qa_tdir.writeFile(outputDir + String.format("/out_QADB_%d.hipo", runNum));
      qa_seq.writeBinSpec(outputDir + String.format("/out_QADB_%d.dat", runNum));
    }

  }
}
