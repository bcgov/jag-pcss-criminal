package ca.bc.gov.open.pcsscriminalapplication.controller;

import ca.bc.gov.open.pcsscriminalapplication.Keys;
import ca.bc.gov.open.pcsscriminalapplication.exception.ORDSException;
import ca.bc.gov.open.pcsscriminalapplication.properties.PcssProperties;
import ca.bc.gov.open.pcsscriminalapplication.utils.DateUtils;
import ca.bc.gov.open.pcsscriminalapplication.utils.LogBuilder;
import ca.bc.gov.open.pcsscriminalcommon.serializer.InstantSerializer;
import ca.bc.gov.open.wsdl.pcss.secure.two.GetFileDetailCriminalSecure;
import ca.bc.gov.open.wsdl.pcss.secure.two.GetFileDetailCriminalSecureResponse;
import ca.bc.gov.open.wsdl.pcss.two.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Slf4j
@Endpoint
@EnableConfigurationProperties(PcssProperties.class)
public class FileController {

    private final RestTemplate restTemplate;
    private final PcssProperties pcssProperties;
    private final LogBuilder logBuilder;

    public FileController(
            RestTemplate restTemplate, PcssProperties pcssProperties, LogBuilder logBuilder) {
        this.restTemplate = restTemplate;
        this.pcssProperties = pcssProperties;
        this.logBuilder = logBuilder;
    }

    @PayloadRoot(namespace = Keys.SOAP_NAMESPACE, localPart = Keys.SOAP_METHOD_FILE_CLOSED)
    @ResponsePayload
    public GetClosedFileResponse getClosedFile(@RequestPayload GetClosedFile getClosedFile)
            throws JsonProcessingException {

        log.info(Keys.LOG_RECEIVED, Keys.SOAP_METHOD_FILE_CLOSED);

        ca.bc.gov.open.wsdl.pcss.one.GetClosedFileRequest getClosedFileRequest =
                getClosedFile.getGetClosedFileRequest() != null
                                && getClosedFile.getGetClosedFileRequest().getGetClosedFileRequest()
                                        != null
                        ? getClosedFile.getGetClosedFileRequest().getGetClosedFileRequest()
                        : new ca.bc.gov.open.wsdl.pcss.one.GetClosedFileRequest();

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pcssProperties.getHost() + Keys.ORDS_CLOSED_FILE)
                        .queryParam(
                                Keys.QUERY_AGENCY_IDENTIFIER, getClosedFileRequest.getAgencyId())
                        .queryParam(
                                Keys.QUERY_AGENT_ID,
                                getClosedFileRequest.getRequestAgencyIdentifierId())
                        .queryParam(Keys.QUERY_PART_ID, getClosedFileRequest.getRequestPartId())
                        .queryParam(Keys.QUERY_REQUEST_DATE, getClosedFileRequest.getRequestDtm())
                        .queryParam(Keys.QUERY_FROM_DATE, getClosedFileRequest.getFromApprDt())
                        .queryParam(Keys.QUERY_TO_DATE, getClosedFileRequest.getToApprDt());

        try {

            log.debug(Keys.LOG_ORDS, Keys.SOAP_METHOD_FILE_CLOSED);

            HttpEntity<ca.bc.gov.open.wsdl.pcss.one.GetClosedFileResponse> response =
                    restTemplate.exchange(
                            builder.build().toUri(),
                            HttpMethod.GET,
                            new HttpEntity<>(new HttpHeaders()),
                            ca.bc.gov.open.wsdl.pcss.one.GetClosedFileResponse.class);

            GetClosedFileResponse getClosedFileResponse =
                    buildClosedFileResponse(response.getBody());

            log.info(Keys.LOG_SUCCESS, Keys.SOAP_METHOD_FILE_CLOSED);

            return getClosedFileResponse;

        } catch (Exception ex) {

            log.error(
                    logBuilder.writeLogMessage(
                            Keys.ORDS_ERROR_MESSAGE,
                            Keys.SOAP_METHOD_FILE_CLOSED,
                            getClosedFileRequest,
                            ex.getMessage()));
            throw new ORDSException();
        }
    }

    private GetClosedFileResponse buildClosedFileResponse(
            ca.bc.gov.open.wsdl.pcss.one.GetClosedFileResponse getClosedFileResponseInner) {

        GetClosedFileResponse getClosedFileResponse = new GetClosedFileResponse();
        GetClosedFileResponce getClosedFileResponce = new GetClosedFileResponce();
        getClosedFileResponce.setGetClosedFileResponse(getClosedFileResponseInner);
        getClosedFileResponse.setGetClosedFileResponce(getClosedFileResponce);

        return getClosedFileResponse;
    }

    @PayloadRoot(namespace = Keys.SOAP_NAMESPACE, localPart = Keys.SOAP_METHOD_FILE_DETAIL)
    @ResponsePayload
    public GetFileDetailCriminalResponse getFileDetailCriminal(
            @RequestPayload GetFileDetailCriminal getFileDetailCriminal)
            throws JsonProcessingException {

        log.info(Keys.LOG_RECEIVED, Keys.SOAP_METHOD_FILE_DETAIL);

        ca.bc.gov.open.wsdl.pcss.one.GetFileDetailCriminalRequest getFileDetailCriminalRequest =
                getFileDetailCriminal.getGetFileDetailCriminalRequest() != null
                                && getFileDetailCriminal
                                                .getGetFileDetailCriminalRequest()
                                                .getGetFileDetailCriminalRequest()
                                        != null
                        ? getFileDetailCriminal
                                .getGetFileDetailCriminalRequest()
                                .getGetFileDetailCriminalRequest()
                        : new ca.bc.gov.open.wsdl.pcss.one.GetFileDetailCriminalRequest();

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pcssProperties.getHost() + Keys.ORDS_FILE_DETAIL)
                        .queryParam(
                                Keys.QUERY_AGENCY_IDENTIFIER,
                                getFileDetailCriminalRequest.getRequestAgencyIdentifierId())
                        .queryParam(
                                Keys.QUERY_PART_ID, getFileDetailCriminalRequest.getRequestPartId())
                        .queryParam(
                                Keys.QUERY_REQUEST_DATE,
                                InstantSerializer.convert(
                                        getFileDetailCriminalRequest.getRequestDtm()))
                        .queryParam(
                                Keys.QUERY_JUSTIN_NO, getFileDetailCriminalRequest.getJustinNo())
                        .queryParam(
                                Keys.QUERY_APPLICATION_CD,
                                getFileDetailCriminalRequest.getApplicationCd());

        try {

            log.debug(Keys.LOG_ORDS, Keys.SOAP_METHOD_FILE_DETAIL);

            HttpEntity<ca.bc.gov.open.wsdl.pcss.one.GetFileDetailCriminalResponse> response =
                    restTemplate.exchange(
                            builder.build().toUri(),
                            HttpMethod.GET,
                            new HttpEntity<>(new HttpHeaders()),
                            ca.bc.gov.open.wsdl.pcss.one.GetFileDetailCriminalResponse.class);

            GetFileDetailCriminalResponse getFileDetailCriminalResponse =
                    buildFileDetailCriminalResponse(response.getBody());

            log.info(Keys.LOG_SUCCESS, Keys.SOAP_METHOD_FILE_DETAIL);

            return getFileDetailCriminalResponse;

        } catch (Exception ex) {
            log.error(
                    logBuilder.writeLogMessage(
                            Keys.ORDS_ERROR_MESSAGE,
                            Keys.SOAP_METHOD_FILE_DETAIL,
                            getFileDetailCriminalRequest,
                            ex.getMessage()));
            throw new ORDSException();
        }
    }

    private GetFileDetailCriminalResponse buildFileDetailCriminalResponse(
            ca.bc.gov.open.wsdl.pcss.one.GetFileDetailCriminalResponse
                    getFileDetailCriminalResponseInner) {

        GetFileDetailCriminalResponse getFileDetailCriminalResponse =
                new GetFileDetailCriminalResponse();
        GetFileDetailCriminalResponse2 getFileDetailCriminalResponse2 =
                new GetFileDetailCriminalResponse2();
        getFileDetailCriminalResponse2.setGetFileDetailCriminalResponse(
                getFileDetailCriminalResponseInner);
        getFileDetailCriminalResponse.setGetFileDetailCriminalResponse(
                getFileDetailCriminalResponse2);

        return getFileDetailCriminalResponse;
    }

    @PayloadRoot(namespace = Keys.SOAP_NAMESPACE, localPart = Keys.SOAP_METHOD_FILE_DETAIL_SECURE)
    @ResponsePayload
    public GetFileDetailCriminalSecureResponse getFileDetailCriminalSecure(
            @RequestPayload GetFileDetailCriminalSecure getFileDetailCriminalSecure)
            throws JsonProcessingException {

        log.info(Keys.LOG_RECEIVED, Keys.SOAP_METHOD_FILE_DETAIL_SECURE);

        ca.bc.gov.open.wsdl.pcss.secure.one.GetFileDetailCriminalRequest
                getFileDetailCriminalRequest =
                        getFileDetailCriminalSecure.getGetFileDetailCriminalSecureRequest() != null
                                        && getFileDetailCriminalSecure
                                                        .getGetFileDetailCriminalSecureRequest()
                                                        .getGetFileDetailCriminalRequest()
                                                != null
                                ? getFileDetailCriminalSecure
                                        .getGetFileDetailCriminalSecureRequest()
                                        .getGetFileDetailCriminalRequest()
                                : new ca.bc.gov.open.wsdl.pcss.secure.one
                                        .GetFileDetailCriminalRequest();

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(
                                pcssProperties.getHost() + Keys.ORDS_SECURE_FILE_DETAIL)
                        .queryParam(
                                Keys.QUERY_AGENCY_IDENTIFIER,
                                getFileDetailCriminalRequest.getRequestAgencyIdentifierId())
                        .queryParam(
                                Keys.QUERY_PART_ID, getFileDetailCriminalRequest.getRequestPartId())
                        .queryParam(
                                Keys.QUERY_REQUEST_DATE,
                                DateUtils.formatORDSDate(
                                        getFileDetailCriminalRequest.getRequestDtm()))
                        .queryParam(
                                Keys.QUERY_JUSTIN_NO, getFileDetailCriminalRequest.getJustinNo())
                        .queryParam(
                                Keys.QUERY_APPLICATION_CD,
                                getFileDetailCriminalRequest.getApplicationCd());

        try {

            log.debug(Keys.LOG_ORDS, Keys.SOAP_METHOD_FILE_DETAIL_SECURE);

            HttpEntity<ca.bc.gov.open.wsdl.pcss.secure.one.GetFileDetailCriminalResponse> response =
                    restTemplate.exchange(
                            builder.build().toUri(),
                            HttpMethod.GET,
                            new HttpEntity<>(new HttpHeaders()),
                            ca.bc.gov.open.wsdl.pcss.secure.one.GetFileDetailCriminalResponse
                                    .class);

            GetFileDetailCriminalSecureResponse getFileDetailCriminalSecureResponse =
                    buildFileDetailCriminalSecureResponse(response.getBody());

            log.info(Keys.LOG_SUCCESS, Keys.SOAP_METHOD_FILE_DETAIL_SECURE);

            return getFileDetailCriminalSecureResponse;

        } catch (Exception ex) {
            log.error(
                    logBuilder.writeLogMessage(
                            Keys.ORDS_ERROR_MESSAGE,
                            Keys.SOAP_METHOD_FILE_DETAIL_SECURE,
                            getFileDetailCriminalRequest,
                            ex.getMessage()));
            throw new ORDSException();
        }
    }

    private GetFileDetailCriminalSecureResponse buildFileDetailCriminalSecureResponse(
            ca.bc.gov.open.wsdl.pcss.secure.one.GetFileDetailCriminalResponse
                    getFileDetailCriminalResponseInner) {

        GetFileDetailCriminalSecureResponse getFileDetailCriminalSecureResponse =
                new GetFileDetailCriminalSecureResponse();
        ca.bc.gov.open.wsdl.pcss.secure.two.GetFileDetailCriminalResponse
                getFileDetailCriminalResponse2 =
                        new ca.bc.gov.open.wsdl.pcss.secure.two.GetFileDetailCriminalResponse();
        getFileDetailCriminalResponse2.setGetFileDetailCriminalResponse(
                getFileDetailCriminalResponseInner);
        getFileDetailCriminalSecureResponse.setGetFileDetailCriminalResponse(
                getFileDetailCriminalResponse2);

        return getFileDetailCriminalSecureResponse;
    }

    @PayloadRoot(namespace = Keys.SOAP_NAMESPACE, localPart = Keys.SOAP_METHOD_SET_FILE_NOTE)
    @ResponsePayload
    public SetFileNoteResponse setFileNote(@RequestPayload SetFileNote setFileNote)
            throws JsonProcessingException {

        log.info(Keys.LOG_RECEIVED, Keys.SOAP_METHOD_SET_FILE_NOTE);

        ca.bc.gov.open.wsdl.pcss.one.SetFileNoteRequest setFileNoteRequest =
                setFileNote.getSetFileNoteRequest() != null
                                && setFileNote.getSetFileNoteRequest().getSetFileNoteRequest()
                                        != null
                        ? setFileNote.getSetFileNoteRequest().getSetFileNoteRequest()
                        : new ca.bc.gov.open.wsdl.pcss.one.SetFileNoteRequest();

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pcssProperties.getHost() + Keys.ORDS_FILE_NOTE);

        HttpEntity<ca.bc.gov.open.wsdl.pcss.one.SetFileNoteRequest> body =
                new HttpEntity<>(setFileNoteRequest, new HttpHeaders());
        try {

            log.debug(Keys.LOG_ORDS, Keys.SOAP_METHOD_SET_FILE_NOTE);

            HttpEntity<ca.bc.gov.open.wsdl.pcss.one.SetFileNoteResponse> response =
                    restTemplate.exchange(
                            builder.build().toUri(),
                            HttpMethod.POST,
                            body,
                            ca.bc.gov.open.wsdl.pcss.one.SetFileNoteResponse.class);

            SetFileNoteResponse setFileNoteResponse = buildFileNoteResponse(response.getBody());

            log.info(Keys.LOG_SUCCESS, Keys.SOAP_METHOD_SET_FILE_NOTE);

            return setFileNoteResponse;

        } catch (Exception ex) {

            log.error(
                    logBuilder.writeLogMessage(
                            Keys.ORDS_ERROR_MESSAGE,
                            Keys.SOAP_METHOD_SET_FILE_NOTE,
                            setFileNoteRequest,
                            ex.getMessage()));
            throw new ORDSException();
        }
    }

    private SetFileNoteResponse buildFileNoteResponse(
            ca.bc.gov.open.wsdl.pcss.one.SetFileNoteResponse setFileNoteResponseInner) {

        SetFileNoteResponse setFileNoteResponse = new SetFileNoteResponse();
        SetFileNoteResponse2 setFileNoteResponse2 = new SetFileNoteResponse2();
        setFileNoteResponse2.setSetFileNoteResponse(setFileNoteResponseInner);
        setFileNoteResponse.setSetFileNoteResponse(setFileNoteResponse2);

        return setFileNoteResponse;
    }

    @PayloadRoot(namespace = Keys.SOAP_NAMESPACE, localPart = Keys.SOAP_METHOD_SET_FILES_NOTE)
    @ResponsePayload
    public SetFilesNoteResponse setFilesNote(@RequestPayload SetFilesNote setFilesNote)
            throws JsonProcessingException {

        log.info(Keys.LOG_RECEIVED, Keys.SOAP_METHOD_SET_FILES_NOTE);

        ca.bc.gov.open.wsdl.pcss.one.SetFilesNoteRequest setFilesNoteRequest =
                setFilesNote.getSetFilesNoteRequest() != null
                        && setFilesNote.getSetFilesNoteRequest().getSetFilesNoteRequest()
                        != null
                        ? setFilesNote.getSetFilesNoteRequest().getSetFilesNoteRequest()
                        : new ca.bc.gov.open.wsdl.pcss.one.SetFilesNoteRequest();

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pcssProperties.getHost() + Keys.ORDS_FILES_NOTE);

        HttpEntity<ca.bc.gov.open.wsdl.pcss.one.SetFilesNoteRequest> body =
                new HttpEntity<>(setFilesNoteRequest, new HttpHeaders());
        try {
            log.debug(Keys.LOG_ORDS, Keys.SOAP_METHOD_SET_FILES_NOTE);
            HttpEntity<ca.bc.gov.open.wsdl.pcss.one.SetFilesNoteResponse> response =
                    restTemplate.exchange(
                            builder.build().toUri(),
                            HttpMethod.POST,
                            body,
                            ca.bc.gov.open.wsdl.pcss.one.SetFilesNoteResponse.class);

            SetFilesNoteResponse setFilesNoteResponse = buildFilesNoteResponse(response.getBody());
            log.info(Keys.LOG_SUCCESS, Keys.SOAP_METHOD_SET_FILES_NOTE);
            return setFilesNoteResponse;
        } catch (Exception ex) {

            log.error(
                    logBuilder.writeLogMessage(
                            Keys.ORDS_ERROR_MESSAGE,
                            Keys.SOAP_METHOD_SET_FILES_NOTE,
                            setFilesNoteRequest,
                            ex.getMessage()));
            throw new ORDSException();
        }
    }

    private SetFilesNoteResponse buildFilesNoteResponse(
            ca.bc.gov.open.wsdl.pcss.one.SetFilesNoteResponse setFilesNoteResponseInner) {

        SetFilesNoteResponse setFilesNoteResponse = new SetFilesNoteResponse();
        SetFilesNoteResponse2 setFilesNoteResponse2 = new SetFilesNoteResponse2();
        setFilesNoteResponse2.setSetFilesNoteResponse(setFilesNoteResponseInner);
        setFilesNoteResponse.setSetFilesNoteResponse(setFilesNoteResponse2);

        return setFilesNoteResponse;
    }

    @PayloadRoot(namespace = Keys.SOAP_NAMESPACE, localPart = Keys.SOAP_METHOD_MERGED_PARTICIPANTS)
    @ResponsePayload
    public GetMergedParticipantsResponse getMergedParticipants(@RequestPayload GetMergedParticipants getMergedParticipants)
            throws JsonProcessingException {

        log.info(Keys.LOG_RECEIVED, Keys.SOAP_METHOD_MERGED_PARTICIPANTS);

        ca.bc.gov.open.wsdl.pcss.one.GetMergedParticipantsRequest getMergedParticipantsRequest =
                getMergedParticipants.getGetMergedParticipantsRequest() != null
                        && getMergedParticipants.getGetMergedParticipantsRequest().getGetMergedParticipantsRequest() != null
                        ? getMergedParticipants.getGetMergedParticipantsRequest().getGetMergedParticipantsRequest()
                        : new ca.bc.gov.open.wsdl.pcss.one.GetMergedParticipantsRequest();

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(pcssProperties.getHost() + Keys.ORDS_PARTICIPANT_MERGED_PARTICIPANTS)
                        .queryParam(Keys.QUERY_TO_DATE, getMergedParticipantsRequest.getToDate())
                        .queryParam(Keys.QUERY_FROM_DATE, getMergedParticipantsRequest.getFromDate());

        HttpEntity<ca.bc.gov.open.wsdl.pcss.one.GetMergedParticipantsRequest> body =
                new HttpEntity<>(getMergedParticipantsRequest, new HttpHeaders());
        try {
            log.debug(Keys.LOG_ORDS, Keys.SOAP_METHOD_MERGED_PARTICIPANTS);
            HttpEntity<ca.bc.gov.open.wsdl.pcss.one.GetMergedParticipantsResponse> response =
                    restTemplate.exchange(
                            builder.build().toUri(),
                            HttpMethod.GET,
                            new HttpEntity<>(new HttpHeaders()),
                            ca.bc.gov.open.wsdl.pcss.one.GetMergedParticipantsResponse.class);

            GetMergedParticipantsResponse getMergedParticipantsResponse = buildMergedParticipantsResponse(response.getBody());
            log.info(Keys.LOG_SUCCESS, Keys.SOAP_METHOD_MERGED_PARTICIPANTS);
            return getMergedParticipantsResponse;
        } catch (Exception ex) {

            log.error(
                    logBuilder.writeLogMessage(
                            Keys.ORDS_ERROR_MESSAGE,
                            Keys.SOAP_METHOD_MERGED_PARTICIPANTS,
                            getMergedParticipantsRequest,
                            ex.getMessage()));
            throw new ORDSException();
        }
    }

    private GetMergedParticipantsResponse buildMergedParticipantsResponse(
            ca.bc.gov.open.wsdl.pcss.one.GetMergedParticipantsResponse getMergedParticipantsResponseInner) {

        GetMergedParticipantsResponse getMergedParticipantsResponse = new GetMergedParticipantsResponse();
        GetMergedParticipantsResponse2 getMergedParticipantsResponse2 = new GetMergedParticipantsResponse2();
        getMergedParticipantsResponse2.setGetMergedParticipantsResponse(getMergedParticipantsResponseInner);
        getMergedParticipantsResponse.setGetMergedParticipantsResponse(getMergedParticipantsResponse2);

        return getMergedParticipantsResponse;
    }
}
