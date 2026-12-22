# Run Group C, Fall 2022, Pass 1

NOTE: for old notes on prescale trains, see [`rgc_su22.md`](rgc_su22.md).

We will use the `sidisdvcs` train.

Before anything, cross check the train and DST run lists:
```bash
for d in $(ls -d /mss/clas12/rg-c/production/fall22/pass1/*/dst); do echo "===== $d ====="; bin/qtl xtrain $d/train/sidisdvcs $d/recon; done
```

## Reheat

We must run reheating on RG-C data to get a more accurate measurement of the Beam Charge Asymmetry (BCA).

> [!IMPORTANT]
> You _must_ `coatjava` version 14.2.5 (or later), since [PR1451 is the primary fix for the BCA](https://github.com/JeffersonLab/coatjava/pull/1451).
> Version 14.2.5 was used in the most recent reheating.

1. make sure all data are on `/cache`; re-cache them if necessary:
    ```bash
    bin/qtl histogram -d rgc_fa22_sidisdvcs --check-cache --skimdir --focus-physics $(ls -d /cache/clas12/rg-c/production/fall22/pass1/*/dst/train/sidisdvcs)
    ```
2. run reheat (which will combine targets' data into a single dataset):
    ```bash
    bin/qtl reheat -m rollover -c 14.2.5 -d rgc_fa22_sidisdvcs -o /volatile/clas12/users/$LOGNAME/reheat/rgc_fa22_sidisdvcs --skimdir $(ls -d /cache/clas12/rg-c/production/fall22/pass1/*/dst/train/sidisdvcs)
    ```

## Run monitoring

> [!CAUTION]
> Check any run-dependent settings in `qa-physics/monitorRead.groovy`, such as beam energy.

> [!IMPORTANT]
> The new BCA timelines are not included with the usual `--focus-physics` option,
> since the "old" QADB timelines produced by `--focus-physics` will be
> deprecated, and BCA timelines from `--focus-physics` are not correct.
>
> New QADB timelines, including the new BCA timelines, are now produced by `--focus-qadb`,
> however, not all the old QADB timelines (`--focus-physics`) have been migrated
> to the new code (`--focus-qadb`) yet. For more details, see
> [QADB timeline code refactor notes](https://github.com/JeffersonLab/clas12-timeline/blob/d8a59315a5ce151ed7c92293d5f55dd2fbf6913d/doc/qadb_refactor.md).
>
> Until the refactor is complete, _both_ options must be used for RG-C.
>
> We also analyze trigger trains, as an additional cross check to the BCA from the scalers.

> [!NOTE]
> The _original_ Pass 1 QADB actually used the `sidisdvcs` skim files _as they are_,
> rather than the reheated files here; it's unlikely to make much of a difference, however.

1. With `--focus-qadb`, for the BCA timelines:
    ```bash
    bin/qtl histogram -d rgc_fa22_sidisdvcs --focus-qadb --check-charge --fast-runnum --submit --skimdir /volatile/clas12/users/$LOGNAME/reheat/rgc_fa22_sidisdvcs
    ```
2. With `--focus-physics`, for the rest of the (old) QADB timelines:
    ```bash
    bin/qtl histogram -d rgc_fa22_sidisdvcs --focus-physics --check-charge --fast-runnum --submit --skimdir /volatile/clas12/users/$LOGNAME/reheat/rgc_fa22_sidisdvcs
    ```
3. With `--focus-trig`, to analyze the trigger trains (_not_ the reheated data):
    ```bash
    bin/qtl histogram -d rgc_fa22_trig --focus-trig --fast-runnum --submit --skimdir /FIXME/need/trigger/trains/from/Nathan
    ```

## Double check that we have all the runs

> [!IMPORTANT]
> In case any runs disappeared from `/cache` while running monitoring, be sure to cross check the output
> runs with those from `/mss`

## Make timelines

Again, 2 commands are needed thanks to the ongoing QADB timelines refactor.

> [!IMPORTANT]
> Add `-p` for an appropriate publishing directory, such as `rgc/Fall2022/qa-physics`.

1. For the BCA timelines, including the trigger trains' histograms:
    ```bash
    bin/qtl analysis -d rgc_fa22_sidisdvcs -T outfiles/rgc_fa22_trig -t qadb -s rgc_fa22
    ```
2. For the rest of the QADB timelines:
    ```bash
    bin/qtl physics -d rgc_fa22_sidisdvcs -s rgc_fa22
    ```

## Update the BCADB

The BCA Database (BCADB) stores BCA values for analyzers. Update it:
- <https://code.jlab.org/hallb/clas12/bcadb>

# List of Runs
```
16843 C
16850 C
16851 C
16852 C
16853 C
16855 C
16856 C
16857 C
16859 C
16860 C
16861 ET
16872 ET
16874 C
16877 C
16878 C
16879 C
16880 C
16881 ND3
16882 ND3
16884 ND3
16887 ND3
16888 ND3
16889 ND3
16890 ND3
16898 ND3
16899 ND3
16901 ND3
16902 ND3
16903 ND3
16904 ND3
16905 ND3
16907 ND3
16908 ND3
16910 ND3
16911 ND3
16912 ND3
16913 ND3
16918 ND3
16922 ND3
16923 ND3
16924 ND3
16925 ND3
16927 ND3
16928 ND3
16929 ND3
16931 ND3
16932 ND3
16933 ND3
16934 ND3
16935 ND3
16943 ND3
16944 ND3
16945 ND3
16946 ND3
16947 ND3
16948 ND3
16950 ND3
16951 ND3
16952 ND3
16958 ND3
16959 ND3
16960 ND3
16961 ND3
16962 ND3
16963 ND3
16964 ND3
16965 ND3
16967 ND3
16968 ND3
16969 ET
16970 ET
16975 ET
16976 ET
16978 ET
16979 ET
16982 NH3
16983 NH3
16984 NH3
16986 NH3
16987 NH3
16988 NH3
16989 NH3
16990 NH3
16991 NH3
16992 NH3
16993 NH3
16995 NH3
16996 NH3
17000 NH3
17001 NH3
17002 NH3
17003 NH3
17008 NH3
17010 NH3
17011 NH3
17014 NH3
17015 NH3
17016 NH3
17019 NH3
17020 NH3
17021 NH3
17022 NH3
17025 NH3
17026 NH3
17027 NH3
17028 NH3
17032 NH3
17039 ND3
17040 ND3
17041 ND3
17043 ND3
17044 ND3
17046 ND3
17047 ND3
17048 ND3
17049 ND3
17050 ND3
17051 ND3
17052 ND3
17053 ND3
17054 ND3
17055 ND3
17056 ND3
17057 ND3
17058 ND3
17059 ND3
17060 ND3
17061 ND3
17063 ND3
17065 ND3
17067 NH3
17069 NH3
17070 NH3
17071 NH3
17073 NH3
17074 NH3
17075 NH3
17076 NH3
17077 NH3
17078 NH3
17079 NH3
17084 NH3
17085 NH3
17086 NH3
17087 NH3
17088 NH3
17092 NH3
17093 NH3
17095 NH3
17096 NH3
17097 NH3
17098 NH3
17100 NH3
17101 NH3
17102 NH3
17118 CH2
17119 CH2
17122 CH2
17123 CH2
17125 CH2
17129 CH2
17130 CH2
17131 CH2
17132 CH2
17133 CH2
17134 CH2
17135 CH2
17138 C
17139 C
17140 C
17144 NH3
17145 NH3
17146 NH3
17147 NH3
17149 NH3
17150 NH3
17151 NH3
17153 NH3
17155 NH3
17156 NH3
17157 NH3
17158 NH3
17159 NH3
17160 NH3
17161 NH3
17162 NH3
17163 NH3
17164 NH3
17165 NH3
17166 NH3
17167 NH3
17168 NH3
17169 NH3
17170 C
17171 C
17173 C
17177 C
17178 C
17179 C
17180 C
17181 C
17182 C
17183 C
17185 NH3
17187 NH3
17188 NH3
17189 NH3
17190 NH3
17191 NH3
17192 NH3
17195 NH3
17197 NH3
17199 NH3
17203 NH3
17204 NH3
17206 NH3
17207 NH3
17211 NH3
17212 NH3
17214 NH3
17215 NH3
17216 NH3
17221 NH3
17222 NH3
17223 NH3
17224 NH3
17225 NH3
17227 ND3
17229 ND3
17230 ND3
17231 ND3
17233 ND3
17236 ND3
17237 ND3
17239 ND3
17240 ND3
17242 ND3
17243 ND3
17244 ND3
17245 ND3
17246 ND3
17248 ND3
17249 ND3
17252 ND3
17253 ND3
17254 ND3
17255 ND3
17258 ND3
17261 ND3
17262 ND3
17263 ND3
17264 ND3
17265 ND3
17266 ND3
17268 ND3
17269 ND3
17270 ND3
17271 ND3
17272 ND3
17273 ND3
17274 ND3
17275 ND3
17276 ND3
17277 ND3
17278 ND3
17281 ND3
17282 ND3
17283 ND3
17284 ND3
17286 ND3
17287 ND3
17288 ND3
17289 ND3
17290 ND3
17292 ND3
17293 ND3
17294 ND3
17295 ND3
17296 ND3
17304 C
17305 C
17306 C
17307 C
17308 C
17310 C
17312 C
17313 C
17314 C
17316 C
17317 C
17319 C
17320 C
17321 C
17322 C
17323 C
17324 C
17325 C
17328 CH2
17329 CH2
17330 CH2
17331 CH2
17332 CH2
17333 CH2
17334 CH2
17336 CH2
17337 CH2
17340 CH2
17342 CH2
17346 CH2
17347 CH2
17348 CH2
17353 NH3
17355 NH3
17356 NH3
17357 NH3
17358 NH3
17359 NH3
17360 NH3
17361 NH3
17362 NH3
17363 NH3
17364 NH3
17366 NH3
17368 NH3
17371 NH3
17373 NH3
17374 NH3
17375 NH3
17376 NH3
17379 NH3
17381 NH3
17382 NH3
17387 CH2
17388 CH2
17390 CH2
17393 CH2
17394 CH2
17397 CH2
17398 CH2
17399 CH2
17400 CH2
17401 CH2
17402 CH2
17403 CH2
17404 CH2
17405 CH2
17406 CH2
17407 CH2
17408 CH2
```
